package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.util.List;
import java.util.Locale;

public final class Report {
    /** Set by the UI; included in the report so that questions can be matched to a version. */
    public static String version = "";

    private Report() {}

    private static int count(List<Diag.Result> l, Diag.State s) {
        int n = 0;
        for (Diag.Result r : l) if (r.state == s) n++;
        return n;
    }

    private static String devices(int n) { return n == 1 ? t("1 module") : n + t(" modules"); }

    /** true only if every queried module answered completely and without faults. */
    public static boolean allClean(List<Diag.Result> l) {
        for (Diag.Result r : l) if (r.state != Diag.State.OK || !r.dtcs.isEmpty()) return false;
        return !l.isEmpty();
    }

    /** Headline that promises no more than was actually read. */
    public static String headline(List<Diag.Result> l) {
        int read = count(l, Diag.State.OK), faults = 0, faulty = 0;
        for (Diag.Result r : l) {
            faults += r.dtcs.size();
            if (!r.dtcs.isEmpty()) faulty++;
        }
        if (read == 0) return t("No module read");
        if (faults > 0) {
            int clean = read - faulty;
            return (faults == 1 ? t("1 fault in ") : faults + t(" faults in ")) + devices(faulty)
                    + (clean == 0 ? "" : clean == 1 ? t(", 1 module without faults") : ", " + clean + t(" modules without faults"));
        }
        String where = read == l.size() ? devices(read) : read + t(" of ") + devices(l.size());
        return t("No faults in ") + where;
    }

    /** What is missing: no answer, unreadable, not queried because of an abort; "" = nothing. */
    public static String gaps(List<Diag.Result> l, int planned) {
        int absent = count(l, Diag.State.ABSENT), bad = l.size() - absent - count(l, Diag.State.OK), rest = planned - l.size();
        String s = absent > 0 ? absent + t(" without response") : "";
        if (bad > 0) s += (s.isEmpty() ? "" : ", ") + bad + t(" not readable");
        if (rest > 0) s += (s.isEmpty() ? "" : ", ") + rest + t(" not queried");
        return s;
    }

    public static String text(String when, Elm elm, List<Diag.Result> results, int planned) {
        StringBuilder b = new StringBuilder("MeganE DTC ").append(version).append(t(" – fault report\n")).append(when).append('\n');
        b.append("Adapter: ").append(elm.name()).append(", ").append(elm.version)
         .append(", ").append(elm.voltage).append("\n\n");
        b.append(headline(results)).append('\n');
        String gaps = gaps(results, planned);
        if (!gaps.isEmpty()) b.append(gaps).append('\n');
        b.append(t("A fixed list of modules is read. openR (multimedia) is not included, and there may be more modules.\n\n"));
        StringBuilder absent = new StringBuilder();
        for (Diag.Result r : results) {
            if (r.state == Diag.State.ABSENT) {
                absent.append(absent.length() > 0 ? ", " : "").append(r.ecu.name());
                continue;
            }
            b.append(r.ecu.name()).append(" [").append(r.ecu.tx).append("]: ");
            if (r.state != Diag.State.OK) { b.append(r.message).append('\n'); continue; }
            b.append(r.dtcs.isEmpty() ? t("no faults") : r.dtcs.size() == 1 ? t("1 fault") : r.dtcs.size() + t(" faults")).append('\n');
            for (Dtc d : r.dtcs) {
                b.append("  ").append(d.text()).append("  ").append(d.state());
                if (d.description() != null) b.append(" – ").append(d.description());
                b.append(" (").append(d.failureType()).append(", Status ")
                 .append(String.format(Locale.ROOT, "%02X", d.status)).append(")\n");
            }
        }
        if (absent.length() > 0) b.append(t("\nNo response: ")).append(absent).append('\n');
        return b.toString();
    }
}
