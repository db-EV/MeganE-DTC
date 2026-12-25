package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** UDS services used by the app: 19 02 (read faults) and 14 (clear faults). Nothing else. */
public final class Diag {
    /** No clearing below this voltage: the module writes to its memory while clearing. */
    static final double MIN_VOLT = 11.8;

    private final Elm elm;
    /** Result of the addressing check per protocol (29 bit yes/no). */
    private final Map<Boolean, Boolean> precise = new HashMap<Boolean, Boolean>();
    /** Diagnostic sessions only while the car is stationary; the UI sets this after asking. */
    public boolean sessions;

    public Diag(Elm elm) { this.elm = elm; }

    public enum State { OK, ABSENT, REFUSED, ERROR }

    public static final class Result {
        public final Ecu ecu;
        public State state = State.ERROR;
        public final List<Dtc> dtcs = new ArrayList<Dtc>();
        public String message = "";
        Result(Ecu e) { ecu = e; }
    }

    public enum Outcome {
        CLEARED, EMPTY,
        /** cleared, but came back immediately */ RETURNED,
        /** refused by the module */ REFUSED,
        /** sent, result unknown */ UNCLEAR,
        /** not sent at all */ NOT_SENT,
        /** not sent; also stop for all remaining modules */ STOP
    }

    public static final class ClearResult {
        public Outcome outcome;
        public Result after;
        public boolean accepted;
        public String message = "";
    }

    /** Last final response; 7F xx 78 ("response pending") is skipped. */
    private byte[] ask(String hex) throws IOException {
        int sid = Integer.parseInt(hex.substring(0, 2), 16);
        byte[] waiting = null;
        for (byte[] p : elm.request(hex)) {
            int a = p[0] & 0xFF;
            if (a == 0x7F && p.length >= 3 && (p[1] & 0xFF) == sid) {
                if ((p[2] & 0xFF) != 0x78) return p;
                waiting = p;
            } else if (a == sid + 0x40) return p;
        }
        return waiting;
    }

    private static int nrc(byte[] p) { return p.length >= 3 && (p[0] & 0xFF) == 0x7F ? p[2] & 0xFF : -1; }

    public interface Progress {
        void at(int index, Ecu ecu);
        boolean cancelled();
    }

    /** Reads all modules. A single one causing trouble does not hold up the others. */
    public List<Result> scan(List<Ecu> ecus, Progress progress) throws IOException {
        List<Result> out = new ArrayList<Result>();
        scan(ecus, progress, out);
        return out;
    }

    /** As above; if aborted, out holds the results read so far. */
    public void scan(List<Ecu> ecus, Progress progress, List<Result> out) throws IOException {
        int busErrors = 0, resets = 0;
        for (int i = 0; i < ecus.size() && !progress.cancelled(); i++) {
            Ecu e = ecus.get(i);
            progress.at(i, e);
            try {
                try { out.add(read(e)); }
                catch (Elm.Timeout | Elm.Restarted x) {
                    if (++resets > 2) throw x;
                    elm.reset();                 // adapter hangs or has restarted: set it up again and read once more
                    out.add(read(e));
                }
                busErrors = 0;
            } catch (Elm.BusError x) {
                if (++busErrors == 3) throw x;   // three times in a row: the bus is really gone
                elm.forget();
                Result r = new Result(e);
                r.message = t("Bus error, please read again");
                out.add(r);
            }
        }
    }

    /** Request in the extended diagnostic session; null if the session cannot be opened. */
    private byte[] inSession(String hex) throws IOException {
        byte[] s = ask("1003");
        if (s != null && nrc(s) >= 0) return null;
        try { return s == null ? null : ask(hex); } finally { ask("1001"); }
    }

    public Result read(Ecu ecu) throws IOException {
        Result r = new Result(ecu);
        elm.select(ecu);
        byte[] p;
        try {
            p = ask("1902AF");               // AF: all faults except "not tested yet"
            if (p == null) p = ask("1902AF");      // single dropouts do happen: ask once more
            if (p != null && nrc(p) == 0x31) p = ask("1902FF");
            if (p != null && nrc(p) == 0x78) {
                int before = elm.answerTime();
                elm.answerTime(0xFF);
                try { p = ask("1902AF"); } finally { elm.answerTime(before); }     // clearing still needs the long timeout
            }
        } catch (IsoTp.Incomplete first) {
            elm.separation(10);
            try { p = ask("1902AF"); }
            catch (IsoTp.Incomplete e) {
                r.message = t("Incomplete response (") + e.getMessage() + t("). The adapter is too weak for this.");
                return r;
            } finally { elm.separation(0); }
        }
        if (p == null) { r.state = State.ABSENT; r.message = t("No response"); return r; }
        int n = nrc(p);
        // Read in the extended session like ddt4all, but never for brakes, steering, airbag etc.
        if ((n == 0x7F || n == 0x7E) && sessions && ecu.group != Ecu.Group.SAFETY) {
            byte[] q;
            try { q = inSession("1902AF"); } catch (IsoTp.Incomplete e) { r.message = t("Incomplete response"); return r; }
            if (q != null) { p = q; n = nrc(p); }
        }
        if (n >= 0) { r.state = State.REFUSED; r.message = nrcText(n); return r; }
        if (p.length < 3 || (p[1] & 0xFF) != 0x02 || (p.length - 3) % 4 != 0) {
            r.message = t("Unexpected response"); return r;
        }
        for (int i = 3; i < p.length; i += 4) {
            int status = p[i + 3] & 0xFF;
            if ((status & 0xAF) == 0) continue;
            r.dtcs.add(new Dtc((p[i] & 0xFF) << 16 | (p[i + 1] & 0xFF) << 8 | (p[i + 2] & 0xFF), status));
        }
        r.state = State.OK;
        return r;
    }

    private static ClearResult no(Outcome o, String why, Result now) {
        ClearResult c = new ClearResult();
        c.outcome = o; c.message = why; c.after = now;
        return c;
    }

    /**
     * Clears the fault memory of one module if all checks have passed.
     * shown: the faults the user has seen and confirmed for clearing.
     * standing: the user has confirmed that the car is stationary. The car itself does not tell us here.
     */
    public ClearResult clear(Ecu ecu, List<Dtc> shown, boolean standing) throws IOException {
        if (!standing) return no(Outcome.STOP, t("Not confirmed that the car is stationary."), null);
        double u = elm.readVoltage();
        if (u < MIN_VOLT) return no(Outcome.STOP, t("The 12 V supply is too low (") + u
                + t(" V). If it drops while a module is writing, the module can lose data."), null);
        Boolean good = precise.get(ecu.is29());
        if (good == null) precise.put(ecu.is29(), good = elm.addressesPrecisely(ecu));
        if (!good) return no(Outcome.STOP, t("The adapter does not address individual modules. ")
                + t("Clearing with it would affect too many of them."), null);

        // Select and read again right before: proves that exactly this module is answering.
        sessions = true;
        elm.forget();
        elm.select(ecu);
        elm.answerTime(0xFF);
        Result now = read(ecu);
        if (now.state != State.OK) return no(Outcome.NOT_SENT, now.message, now);
        if (now.dtcs.isEmpty()) return no(Outcome.EMPTY, "", now);
        for (Dtc d : now.dtcs) {
            boolean known = false;
            for (Dtc s : shown) known |= s.code == d.code;
            if (!known) return no(Outcome.NOT_SENT, t("There is a new fault (") + d.text()
                    + t("). Look at the list first."), now);
            if (ecu.group == Ecu.Group.SAFETY && d.active()) return no(Outcome.NOT_SENT, d.text()
                    + t(" is currently active. On safety systems the app only clears stored faults."), now);
        }

        elm.arm(ecu);
        ClearResult c = new ClearResult();
        boolean pending = false;
        byte[] p;
        try {
            p = ask("14FFFFFF");
            int n = p == null ? -1 : nrc(p);
            // Only if the session is the obstacle. Any other refusal is final.
            if (n == 0x7F || n == 0x7E || n == 0x11) {
                byte[] q = inSession("14FFFFFF");
                if (q != null) { p = q; n = nrc(p); }
            }
            c.accepted = p != null && n < 0;
            pending = n == 0x78;
            c.message = p == null ? t("No response to the clear command") : n >= 0 ? nrcText(n) : "";
        } catch (IsoTp.Incomplete e) {
            c.message = t("Corrupted response");
        } catch (Elm.BusError e) {
            c.message = t("Bus error while sending, please try again");
        } finally { elm.forget(); }
        if (pending) {                       // still clearing: wait briefly, or the check would read the old state
            try { Thread.sleep(2000); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException(t("Cancelled")); }
        }
        elm.select(ecu);
        c.after = read(ecu);
        c.outcome = c.after.state != State.OK ? Outcome.UNCLEAR
                : c.after.dtcs.isEmpty() ? Outcome.CLEARED
                : c.accepted ? Outcome.RETURNED : pending ? Outcome.UNCLEAR : Outcome.REFUSED;
        return c;
    }

    public static String nrcText(int n) {
        switch (n) {
            case 0x10: return t("Rejected");
            case 0x11: return t("Function not supported");
            case 0x12: case 0x31: return t("Request not supported");
            case 0x21: return t("Module busy, please repeat");
            case 0x22: return t("Conditions not met (e.g. car moving, charging or not in READY)");
            case 0x33: return t("Locked: security access required");
            case 0x34: return t("Locked: security gateway authentication required");
            case 0x72: return t("Write error in the module");
            case 0x78: return t("Module is still working");
            case 0x7E: case 0x7F: return t("Not allowed in this diagnostic session");
            default: return String.format(Locale.ROOT, t("Rejected (code %02X)"), n);
        }
    }
}
