package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Assembles the ELM327's raw frames (ATH1, ATS0) into UDS responses (ISO 15765-2). */
public final class IsoTp {
    private IsoTp() {}

    /** Response arrived only in part: adapter buffer too small or flow control missing. */
    public static final class Incomplete extends IOException {
        public Incomplete(String m) { super(m); }
    }

    public static List<byte[]> parse(List<String> lines, String rx) throws Incomplete {
        List<byte[]> out = new ArrayList<byte[]>();
        byte[] buf = null;
        int have = 0, next = 0;
        for (String raw : lines) {
            String s = raw.replace(" ", "").toUpperCase(Locale.ROOT);
            if (!s.startsWith(rx) || !s.matches("[0-9A-F]+")) continue;
            s = s.substring(rx.length());
            if (s.length() < 2 || s.length() % 2 != 0) throw new Incomplete(t("corrupted frame"));
            byte[] f = hex(s);
            int type = (f[0] & 0xF0) >> 4;
            if (type == 0) {
                int n = f[0] & 0x0F;
                if (n == 0 || n > f.length - 1) throw new Incomplete(t("corrupted frame"));
                byte[] p = new byte[n];
                System.arraycopy(f, 1, p, 0, n);
                out.add(p);
            } else if (type == 1) {
                if (f.length < 8) throw new Incomplete(t("corrupted frame"));
                int len = ((f[0] & 0x0F) << 8) | (f[1] & 0xFF);
                if (len < 8) throw new Incomplete(t("corrupted frame"));
                buf = new byte[len];
                have = Math.min(6, buf.length);
                System.arraycopy(f, 2, buf, 0, have);
                next = 1;
            } else if (type == 2 && buf != null) {
                if ((f[0] & 0x0F) != next) throw new Incomplete(t("frame lost"));
                next = (next + 1) & 0x0F;
                int n = Math.min(f.length - 1, buf.length - have);
                System.arraycopy(f, 1, buf, have, n);
                have += n;
                if (have == buf.length) { out.add(buf); buf = null; }
            }
        }
        if (buf != null) throw new Incomplete(t("only ") + have + t(" of ") + buf.length + t(" bytes received"));
        return out;
    }

    public static byte[] hex(String s) {
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return b;
    }
}
