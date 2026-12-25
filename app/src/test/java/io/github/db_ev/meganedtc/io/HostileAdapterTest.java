package io.github.db_ev.meganedtc.io;

import static org.junit.Assert.*;

import java.io.IOException;
import java.util.Random;
import org.junit.Test;
import io.github.db_ev.meganedtc.core.Diag;
import io.github.db_ev.meganedtc.core.Ecu;
import io.github.db_ev.meganedtc.core.Elm;

/** Adapter that sends garbage: the app must give up with an IOException, not crash or hang. */
public class HostileAdapterTest {
    private abstract static class Fake extends QueueTransport {
        @Override public void open() { }
        @Override public void close() { }
        @Override public String name() { return "Test"; }
        void say(String s) { byte[] b = s.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1); feed(b, b.length); }
    }

    @Test(timeout = 20000) public void endlessStream() {
        Fake f = new Fake() {
            @Override public void write(byte[] d) { feed(new byte[MAX * 4], MAX * 4); }
        };
        try { new Elm(f).open(); fail(); } catch (IOException expected) { }
    }

    @Test(timeout = 20000) public void streamFasterThanReader() {
        Fake f = new Fake() {
            @Override public void write(byte[] d) { }
            @Override public int read(long ms) { return 'A'; }
        };
        try { new Elm(f).open(); fail(); } catch (IOException expected) { }
    }

    @Test(timeout = 20000) public void longVersionTextIsCut() throws Exception {
        final StringBuilder big = new StringBuilder();
        for (int i = 0; i < 5000; i++) big.append("X\u0007");
        Fake f = new Fake() {
            @Override public void write(byte[] d) { say((new String(d).startsWith("ATI") ? big : "OK") + "\r>"); }
        };
        Elm e = new Elm(f);
        e.open();
        assertEquals(40, e.version.length());
    }

    @Test(timeout = 120000) public void randomAnswersOnlyCauseIoErrors() {
        final String[] bits = {"765", "18DAF1DB", "10", "0FFF", "21", "22", "59", "02", "AF", "7F", "78", "00", "FF",
                "03", "54", "\r", " ", "NO DATA", "?", "G", "1", "\u00e4", "037F1978", "1000", "0159"};
        for (int seed = 0; seed < 100000; seed++) {
            final Random r = new Random(seed);
            Fake f = new Fake() {
                @Override public void write(byte[] d) {
                    if (new String(d).startsWith("AT")) { say("OK\r>"); return; }
                    StringBuilder b = new StringBuilder(r.nextBoolean() ? "765" : "18DAF1DB");
                    for (int i = r.nextInt(14); i > 0; i--) b.append(bits[r.nextInt(bits.length)]);
                    say(b + "\r>");
                }
            };
            try {
                Elm e = new Elm(f);
                e.open();
                Diag g = new Diag(e);
                g.sessions = true;
                for (Ecu x : Ecu.all()) if (x.rx.equals("765") || x.rx.equals("18DAF1DB")) {
                    g.clear(x, g.read(x).dtcs, true);
                }
            } catch (IOException expected) { }
        }
    }
}
