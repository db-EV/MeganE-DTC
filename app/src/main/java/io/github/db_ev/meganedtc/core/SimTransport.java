package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Simulated adapter with invented faults: the app's demo mode and the basis of the tests. */
public class SimTransport implements Transport {
    private static final String KNOWN = "ATZ|ATI|ATRV|AT[ELSHM][01]|ATCAF[01]|ATAL|ATAT[012]|ATST[0-9A-F]{2}"
            + "|ATSP[0-9A-C]|ATCP[0-9A-F]{2}|ATSH([0-9A-F]{3}|[0-9A-F]{6})|ATFCSH([0-9A-F]{3}|[0-9A-F]{8})"
            + "|ATFCSD[0-9A-F]{6}|ATFCSM[01]|ATCRA([0-9A-F]{3}|[0-9A-F]{8})";

    protected final ArrayDeque<Integer> out = new ArrayDeque<Integer>();
    private final Map<String, String> faults = new TreeMap<String, String>();   // request ID -> DTC hex
    private final StringBuilder in = new StringBuilder();
    private String cp, sh, cra, fcsh, session;
    private boolean fc, echo;
    private final int delayMs;
    /** For tests */
    public int refuse = 0x7F;
    public boolean smallBuffer, noBus, sessionOnly, ignoresHeader;
    /** This many of the next bus requests end in CAN ERROR or without any response (adapter hangs). */
    public int busErrors, hangs;
    public String fcsd = "", volt = "13.1V";
    /** Everything that ended up "on the bus": address:data */
    public final List<String> bus = new ArrayList<String>();

    public SimTransport(int delayMs) {
        this.delayMs = delayMs;
        defaults();
        echo = false;
        faults.put("18DADAF1", "0A9F0028" + "C1110008");
        faults.put("18DADBF1", "");
        faults.put("18DADDF1", "0562162F");
        faults.put("18DADEF1", "0D560028" + "1C2E0028" + "D1558728");
        faults.put("18DADFF1", "");
        faults.put("18DA98F1", "");
        faults.put("18DAD4F1", "");
        faults.put("745", "9A011128" + "C1408728" + "93456429");
        faults.put("743", "");
        faults.put("744", "A4861928");
        faults.put("7CA", "AE06140B");
        faults.put("18DA2DF1", "");
        faults.put("742", "44011129");
        faults.put("752", "901F1328");
        faults.put("7B7", "");                               // only with ticked equipment
        faults.put("73D", "");
        faults.put("7D4", "57412108");
        for (Ecu e : Ecu.all()) if (!faults.containsKey(e.tx)) faults.put(e.tx, "");
    }

    /** State after power-up: echo on, default address = broadcast to everyone. */
    private void defaults() { cp = "18"; sh = ""; cra = ""; fcsh = ""; session = ""; fc = false; echo = true; }

    /** Adapter restart, e.g. due to a loose contact. */
    public void restart() { defaults(); in.setLength(0); emit("\r\rELM327 v1.5\r\r>"); }

    public void open() {}
    public void close() {}
    public String name() { return t("Demo (simulated)"); }

    public int read(long timeoutMs) { Integer c = out.poll(); return c == null ? -1 : c; }

    protected void emit(String s) { for (char c : s.toCharArray()) out.add((int) c); }

    public void write(byte[] data) {
        for (byte b : data) {
            if (b != '\r') { in.append((char) b); continue; }
            String cmd = in.toString().trim().toUpperCase(Locale.ROOT);
            in.setLength(0);
            if (delayMs > 0 && !cmd.startsWith("AT"))
                try { Thread.sleep(delayMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            if (hangs > 0 && !cmd.startsWith("AT")) { hangs--; continue; }
            String e = echo ? cmd + "\r" : "";
            emit(e + answer(cmd) + "\r\r>");
        }
    }

    private String answer(String c) {
        if (c.equals("ATZ")) { defaults(); return "ELM327 v1.5 (Demo)"; }
        if (c.equals("ATI")) return "ELM327 v1.5 (Demo)";
        if (c.equals("ATRV")) return volt;
        if (c.startsWith("AT")) {
            if (!c.matches(KNOWN)) return "?";
            if (c.startsWith("ATE")) echo = c.endsWith("1");
            else if (c.startsWith("ATSP")) { sh = ""; cra = ""; }
            else if (c.startsWith("ATCP")) cp = c.substring(4);
            else if (c.startsWith("ATSH")) sh = c.substring(4);
            else if (c.startsWith("ATCRA")) cra = c.substring(5);
            else if (c.startsWith("ATFCSH")) fcsh = c.substring(6);
            else if (c.startsWith("ATFCSD")) fcsd = c.substring(6);
            else if (c.startsWith("ATFCSM")) fc = c.endsWith("1");
            return "OK";
        }
        if (!c.matches("[0-9A-F]{2,}")) return "?";
        if (c.length() % 2 == 1) c = c.substring(0, c.length() - 1);   // last digit = number of responses
        if (noBus || busErrors > 0) { busErrors--; return "CAN ERROR"; }
        String id = sh.isEmpty() || ignoresHeader ? "BROADCAST" : sh.length() == 6 ? cp + sh : sh;
        bus.add(id + ":" + c);
        StringBuilder all = new StringBuilder();
        for (String ecu : new ArrayList<String>(faults.keySet())) {
            if (!id.equals(ecu) && !id.equals("BROADCAST")) continue;
            String rx = null;
            for (Ecu e : Ecu.with(java.util.EnumSet.allOf(Ecu.Option.class))) if (e.tx.equals(ecu)) rx = e.rx;
            String r = ecuAnswer(ecu, rx, c);
            if (rx.startsWith(cra)) all.append(all.length() > 0 ? "\r" : "").append(r);
        }
        return all.length() == 0 ? "NO DATA" : all.toString();
    }

    private String ecuAnswer(String id, String rx, String c) {
        String f = faults.get(id);
        boolean ext = session.equals(id);
        if (c.equals("1902AF") && sessionOnly && !ext) return frames("7F197F", id, rx);
        if (c.equals("1902AF")) return frames("5902FF" + f, id, rx);
        if (c.equals("1003")) { session = id; return frames("5003003201F4", id, rx); }
        if (c.equals("1001")) { session = ""; return frames("5001003201F4", id, rx); }
        if (c.equals("14FFFFFF")) {
            if (id.equals("752")) return frames("7F1434", id, rx);                       // gateway locked
            if (id.equals("745") && !ext) return frames(String.format("7F14%02X", refuse), id, rx);
            faults.put(id, id.equals("18DADDF1") ? "0562162F" : "");                      // an active fault comes back
            return (id.equals("18DADEF1") ? frames("7F1478", id, rx) + "\r" : "") + frames("54", id, rx);
        }
        return frames("7F" + c.substring(0, 2) + (c.startsWith("14") ? "13" : "11"), id, rx);
    }

    private String frames(String hex, String id, String rx) {
        int n = hex.length() / 2;
        if (n <= 7) return rx + pad(String.format("%02X", n) + hex);
        StringBuilder b = new StringBuilder(rx).append(String.format("1%03X", n)).append(hex.substring(0, 12));
        if (!fc || !fcsh.equals(id)) return b.toString();                        // without flow control it ends here
        if (smallBuffer && fcsd.equals("300000")) return b + "\rBUFFER FULL";
        int seq = 1;
        for (int i = 12; i < hex.length(); i += 14)
            b.append('\r').append(rx).append(pad(String.format("2%X", seq++ & 15)
                    + hex.substring(i, Math.min(i + 14, hex.length()))));
        return b.toString();
    }

    private static String pad(String s) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < 16) b.append("AA");
        return b.toString();
    }

    /** For tests: set and inspect the fault list of a module. */
    public void setFaults(String tx, String dtcHex) {
        if (dtcHex == null) faults.remove(tx); else faults.put(tx, dtcHex);
    }
    public String faults(String tx) { return faults.get(tx); }
}
