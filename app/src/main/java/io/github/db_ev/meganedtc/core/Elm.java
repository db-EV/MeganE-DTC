package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Controls an ELM327-compatible adapter. Not thread-safe: use from one thread only. */
public final class Elm {
    private static final int LOG_MAX = 400000;

    /**
     * The app cannot send anything to the car beyond these requests, whatever the rest of the code does:
     * read faults, open/close a diagnostic session, clear faults.
     * No programming, coding, resetting, actuator tests or security access.
     */
    private static final Set<String> ALLOWED = new HashSet<String>(Arrays.asList(
            "1902AF", "1902FF", "1003", "1001", "14FFFFFF"));

    /** No valid response has more characters (ISO-TP: at most 4095 bytes). */
    private static final int MAX_CHARS = 1 << 16;

    private final Transport t;
    private final StringBuilder log = new StringBuilder();
    private String protocol = "";
    private Ecu current;
    private boolean ready;
    /** Module that has just provably answered itself; clearing is only possible there. */
    private Ecu armed;
    public String version = "?";
    public String voltage = "?";
    /** false: the adapter measures nonsense (some clones, e.g. 28 V); the voltage check is then skipped. */
    public boolean voltageOk;
    /** false: clone without ATFC commands; long responses may then be missing. */
    public boolean flowControl = true;
    private int wait = 0x80;

    public Elm(Transport t) { this.t = t; }

    public void open() throws IOException {
        t.open();
        reset();
    }

    /** Restarts and sets up the adapter, e.g. when it hangs. */
    public void reset() throws IOException {
        ready = false;
        forget();
        try { command("ATZ", 5000); } catch (Timeout e) {
            command("ATZ", 5000);
            for (int i = 0; t.read(700) >= 0; i++) if (i > MAX_CHARS) throw flood(); /* wait for a late first response, or everything shifts by one line */
        }
        command("ATM0", 2000);              // do not store the protocol choice permanently in the adapter
        must("ATE0"); must("ATL0"); must("ATS0"); must("ATH1"); must("ATCAF1");
        List<String> v = command("ATI", 2000);
        if (!v.isEmpty()) version = tidy(v.get(v.size() - 1));
        readVoltage();
        command("ATAL", 2000);
        command("ATAT0", 2000);
        command("ATST80", 2000);            // 0x80 * 4 ms = approx. 0.5 s
        ready = true;
    }

    public void close() { t.close(); }

    public String name() { return t.name(); }

    public synchronized String log() { return log.toString(); }

    private synchronized void log(String s) {
        if (log.length() > LOG_MAX) log.delete(0, LOG_MAX / 4);
        log.append(s).append('\n');
    }

    public static final class Timeout extends IOException {
        Timeout(String cmd) { super(t("Adapter does not respond to ") + cmd); }
    }

    /** The adapter has restarted and sends to its default address again (all modules). */
    public static final class Restarted extends IOException {
        Restarted() { super(t("The adapter restarted in between. Check the plug and reconnect.")); }
    }

    private IOException flood() {
        forget();
        return new IOException(t("The adapter keeps sending data. It is faulty or not an OBD adapter."));
    }

    /** Text from the adapter is untrusted: printable characters only, and short. */
    private static String tidy(String s) {
        s = s.replaceAll("[^ -~]", "");
        return s.length() > 40 ? s.substring(0, 40) : s;
    }

    private static boolean banner(String s) {
        String u = s.toUpperCase(Locale.ROOT);
        return u.contains("ELM") || u.contains("RESET");
    }

    private void must(String cmd) throws IOException {
        List<String> r = command(cmd, 3000);
        for (String s : r) if (s.contains("OK")) return;
        throw new IOException(t("Adapter rejects ") + cmd + t(": ") + r);
    }

    private boolean ok(String cmd) throws IOException {
        for (String s : command(cmd, 3000)) if (s.contains("OK")) return true;
        return false;
    }

    /** Sends one line and reads up to the '>' prompt. */
    private List<String> command(String cmd, long timeoutMs) throws IOException {
        boolean at = cmd.startsWith("AT");
        if (!at && !ALLOWED.contains(cmd)) throw new IllegalArgumentException("Not allowed: " + cmd);
        if (cmd.equals("14FFFFFF") && (armed == null || armed != current))
            throw new IllegalStateException("Clearing without a prior check");
        boolean start = cmd.equals("ATZ") || cmd.equals("ATI");
        StringBuilder rest = new StringBuilder();
        for (int c; (c = t.read(0)) >= 0; ) {
            rest.append((char) c);
            if (rest.length() > MAX_CHARS) throw flood();
        }
        // An adapter is silent after the prompt. If something arrives anyway, it has restarted (even if the
        // message is garbled), or requests and responses are out of step: send nothing more.
        if (ready && !rest.toString().replaceAll("[\\s\\x00]", "").isEmpty()) { forget(); log("  (restart) " + rest); throw new Restarted(); }
        t.write((cmd + "\r").getBytes("US-ASCII"));
        long end = System.nanoTime() + timeoutMs * 1000000L;
        StringBuilder sb = new StringBuilder();
        while (true) {
            long left = (end - System.nanoTime()) / 1000000L;
            int c = left > 0 ? t.read(left) : -1;
            if (c < 0) { log("> " + cmd + "\n  (timeout) " + sb); throw new Timeout(cmd); }
            if (c == '>') break;
            if (c != 0) sb.append((char) c);
            if (sb.length() > MAX_CHARS) throw flood();
        }
        List<String> out = new ArrayList<String>();
        boolean echo = false;
        for (String s : sb.toString().split("[\r\n]+")) {
            s = s.trim();
            if (s.equalsIgnoreCase(cmd)) echo = true;
            else if (s.length() > 0) out.add(s);
        }
        log("> " + cmd + "\n  " + out);
        // We switched echo off. If it is back, all other settings are lost as well.
        if (!start && (banner(sb.toString()) || (!at && echo))) { forget(); throw new Restarted(); }
        return out;
    }

    /** Forgets all assumptions about the adapter: the next selection sets protocol and addresses again. */
    public void forget() { current = null; armed = null; protocol = ""; }

    /** Enables clearing for the selected module; call only right after its valid response. */
    void arm(Ecu e) { if (e == current) armed = e; }

    /**
     * Proves that the adapter honours the target address: request to "other" while listening to "e".
     * If "e" answers anyway, the request went to everyone, and clearing would not be limited to one module.
     */
    public boolean addressesPrecisely(Ecu e) throws IOException {
        Ecu other = null;
        for (Ecu x : Ecu.all())
            if (x.is29() == e.is29() && !x.tx.equals(e.tx) && x.group != Ecu.Group.SAFETY) { other = x; break; }
        forget();
        address(other.tx, e);
        try { return request("1902AF", e.rx).isEmpty(); }
        catch (IsoTp.Incomplete x) { return false; }
        finally { forget(); }
    }

    public void select(Ecu e) throws IOException {
        if (e == current) return;
        address(e.tx, e);
        current = e;
    }

    private void address(String tx, Ecu e) throws IOException {
        current = null;
        armed = null;
        String p = e.is29() ? "7" : "6";     // ISO 15765-4, 500 kbit/s, 29 or 11 bit
        if (!p.equals(protocol)) {
            must("ATSP" + p);
            must("ATE0"); must("ATH1"); must("ATS0"); must("ATCAF1");   // some clones reset this on ATSP
            protocol = p;
        }
        if (e.is29()) { must("ATCP" + tx.substring(0, 2)); must("ATSH" + tx.substring(2)); }
        else must("ATSH" + tx);
        // Renault does not answer on "request + 8", so address flow control explicitly.
        flowControl = ok("ATFCSH" + tx) && ok("ATFCSD300000") && ok("ATFCSM1");
        must("ATCRA" + e.rx);
        answerTime(0x80);
    }

    /** Slower transfer for adapters with a small buffer (minimum separation time in ms). */
    public void separation(int ms) throws IOException {
        if (flowControl) ok(String.format(Locale.ROOT, "ATFCSD3000%02X", ms));
    }

    /** How long the adapter waits for (further) responses, in units of 4 ms. */
    public void answerTime(int units) throws IOException {
        wait = units;
        command(String.format(Locale.ROOT, "ATST%02X", units), 2000);
    }

    public int answerTime() { return wait; }

    /** 12 V supply at the connector, or NaN if the adapter gives no usable value. */
    public double readVoltage() throws IOException {
        voltageOk = false;
        for (String s : command("ATRV", 2000)) {
            voltage = t("not measurable (adapter shows ") + tidy(s) + ")";
            try {
                double v = Double.parseDouble(s.toUpperCase(Locale.ROOT).replace("V", "").trim());
                if (v >= 6 && v <= 18) { voltage = tidy(s); voltageOk = true; return v; }
            } catch (NumberFormatException ignored) { }
        }
        return Double.NaN;
    }

    /** Sends a UDS request; empty list = the module did not answer. */
    public List<byte[]> request(String hex) throws IOException {
        if (current == null) throw new Restarted();     // selection was lost due to a restart
        return request(hex, current.rx);
    }

    private List<byte[]> request(String hex, String rx) throws IOException {
        // Single bus errors are normal (about 3 % in the log of one Megane). Reads are retried, clears are not.
        for (int i = 1; ; i++) {
            try { return requestOnce(hex, rx); }
            catch (BusError e) { if (i == 3 || hex.startsWith("14")) throw e; }
            try { Thread.sleep(100); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException(t("Cancelled")); }
        }
    }

    private List<byte[]> requestOnce(String hex, String rx) throws IOException {
        List<String> r = command(hex, 15000);
        for (String s : r) {
            String u = s.toUpperCase(Locale.ROOT);
            if (u.contains("BUFFER FULL")) throw new IsoTp.Incomplete(t("adapter buffer full"));
            if (u.contains("RX ERROR") || u.contains("DATA ERROR")) throw new IsoTp.Incomplete(t("transmission error"));
            if (u.contains("CAN ERROR") || u.contains("UNABLE TO CONNECT") || u.contains("BUS ERROR"))
                throw new BusError();
            if (u.equals("?") || u.contains("STOPPED")) throw new IOException("Adapter: " + s);
        }
        return IsoTp.parse(r, rx);
    }

    public static final class BusError extends IOException {
        BusError() { super(t("The adapter cannot reach the CAN bus. Is the car in READY, and is the plug seated?")); }
    }
}
