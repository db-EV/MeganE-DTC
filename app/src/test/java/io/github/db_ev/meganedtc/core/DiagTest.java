package io.github.db_ev.meganedtc.core;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class DiagTest {
    private SimTransport sim;
    private Elm elm;
    private Diag diag;

    @org.junit.After public void resetLanguage() { Lang.set("en"); }

    @Before public void setUp() throws Exception {
        Lang.set("en");
        sim = new SimTransport(0);
        elm = new Elm(sim);
        elm.open();
        diag = new Diag(elm);
    }

    private static Ecu ecu(String tx) {
        for (Ecu e : Ecu.all()) if (e.tx.equals(tx)) return e;
        throw new IllegalArgumentException(tx);
    }

    private Diag.ClearResult clear(String tx) throws Exception {
        return diag.clear(ecu(tx), diag.read(ecu(tx)).dtcs, true);
    }

    private long clears() {
        long n = 0;
        for (String b : sim.bus) if (b.contains(":14")) n++;
        return n;
    }

    @Test public void decodesCodes() {
        assertEquals("P0AA6-00", new Dtc(0x0AA600, 8).text());
        assertEquals("U2143-61", new Dtc(0xE14361, 8).text());   // examples from a real R5 report
        assertEquals("B2486-19", new Dtc(0xA48619, 8).text());
        assertEquals("B24E9-02", new Dtc(0xA4E902, 8).text());
        assertEquals("C0040-13", new Dtc(0x404013, 8).text());
        assertEquals("High-voltage battery, positive contactor: stuck closed", new Dtc(0x0AA100, 8).description());
        assertEquals("Lost communication with DC/DC converter", new Dtc(0xC29800, 8).description());
        assertNull(new Dtc(0xE14361, 8).description());          // manufacturer-specific
        assertEquals("Active", new Dtc(0, 0x2F).state());
        assertEquals("Stored", new Dtc(0, 0x28).state());
    }

    @Test public void multiFrame29And11Bit() throws Exception {
        Diag.Result r = diag.read(ecu("18DADEF1"));
        assertEquals(Diag.State.OK, r.state);
        assertEquals(3, r.dtcs.size());
        assertEquals("U1155-87", r.dtcs.get(2).text());
        assertEquals(3, diag.read(ecu("745")).dtcs.size());
        assertEquals(0, diag.read(ecu("743")).dtcs.size());
        sim.setFaults("73F", null);
        assertEquals(Diag.State.ABSENT, diag.read(ecu("73F")).state);
    }

    @Test public void veryLongAnswerWrapsSequence() throws Exception {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 120; i++) b.append(String.format("%04X0028", i));
        sim.setFaults("18DADBF1", b.toString());
        Diag.Result r = diag.read(ecu("18DADBF1"));
        assertEquals(120, r.dtcs.size());
        assertEquals("P0077-00", r.dtcs.get(119).text());
    }

    @Test public void untestedEntriesAreHidden() throws Exception {
        sim.setFaults("743", "0A9F0050" + "0A9E0010");
        assertEquals(0, diag.read(ecu("743")).dtcs.size());
    }

    @Test public void smallBufferFallsBackToSlowTransfer() throws Exception {
        sim.smallBuffer = true;
        assertEquals(3, diag.read(ecu("18DADEF1")).dtcs.size());
        assertEquals("300000", sim.fcsd);
    }

    @Test public void lostFrameIsNeverShownAsResult() throws Exception {
        List<String> l = Arrays.asList("76510135902FF0A9F00", "76522AAAAAAAAAAAAAA");
        try { IsoTp.parse(l, "765"); fail(); } catch (IsoTp.Incomplete expected) { }
        try { IsoTp.parse(l.subList(0, 1), "765"); fail(); } catch (IsoTp.Incomplete expected) { }
        assertTrue(IsoTp.parse(new ArrayList<String>(Arrays.asList("NO DATA")), "765").isEmpty());
    }

    @Test public void clearPlainPendingAndSession() throws Exception {
        for (String tx : new String[] {"18DADAF1", "18DADEF1", "745"}) {
            Diag.ClearResult c = clear(tx);
            assertTrue(tx, c.accepted);
            assertEquals(tx, 0, c.after.dtcs.size());
        }
        assertTrue(elm.log().contains("> 1003") && elm.log().contains("> 1001"));
    }

    @Test public void activeFaultReturnsAndLockedGatewayIsReported() throws Exception {
        Diag.ClearResult c = clear("18DADDF1");
        assertTrue(c.accepted);
        assertEquals(1, c.after.dtcs.size());
        c = clear("752");
        assertFalse(c.accepted);
        assertTrue(c.message.contains("security gateway"));
        assertEquals(1, c.after.dtcs.size());
    }

    @Test public void sessionIsOpenedWhenNeeded() throws Exception {
        sim.sessionOnly = true;
        assertEquals(Diag.State.REFUSED, diag.read(ecu("745")).state);   // no session unless the car is confirmed stationary
        diag.sessions = true;
        assertEquals(3, diag.read(ecu("745")).dtcs.size());
        sim.refuse = 0x11;
        assertTrue(clear("745").accepted);
        assertEquals(0, diag.read(ecu("745")).dtcs.size());
        sim.sessionOnly = false;
        clear("752");
        String l = elm.log();
        assertFalse(l.substring(l.lastIndexOf("ATSH752")).contains("> 1003"));   // locked: no second attempt
    }

    @Test public void noBus() throws Exception {
        sim.noBus = true;
        try { diag.scan(Ecu.all(), ALL); fail(); } catch (Elm.BusError expected) { }
    }

    @Test public void scanOnlyReads() throws Exception {
        List<Diag.Result> rs = new ArrayList<Diag.Result>();
        for (Ecu e : Ecu.all()) rs.add(diag.read(e));
        for (String line : elm.log().split("\n"))
            if (line.startsWith("> ") && !line.startsWith("> AT")) assertTrue(line, line.startsWith("> 1902"));
        System.out.println(Report.text("Test", elm, rs, rs.size()));
    }

    // ------------------------------------------------------------ Safety

    private void blocked(String tx, Diag.Outcome o) throws Exception {
        assertEquals(o, clear(tx).outcome);
        assertEquals("No clear command may reach the bus", 0, clears());
    }

    @Test public void standingMustBeConfirmed() throws Exception {
        List<Dtc> shown = diag.read(ecu("744")).dtcs;
        assertEquals(Diag.Outcome.STOP, diag.clear(ecu("744"), shown, false).outcome);
        assertEquals(0, clears());
        assertEquals(Diag.Outcome.CLEARED, diag.clear(ecu("744"), shown, true).outcome);
    }

    @Test public void notWithWeakBattery() throws Exception {
        sim.volt = "11.4V";
        blocked("744", Diag.Outcome.STOP);
        assertTrue(elm.voltageOk);
        sim.volt = "28.3V";                                  // as reported by a real adapter
        assertTrue(Double.isNaN(elm.readVoltage()));
        assertFalse(elm.voltageOk);
        assertTrue(elm.voltage.contains("28.3V"));
        sim.volt = "0.0V";                                   // clone without measurement: not an obstacle
        assertEquals(Diag.Outcome.CLEARED, clear("744").outcome);
    }

    @Test public void notWithAdapterThatBroadcasts() throws Exception {
        sim.ignoresHeader = true;
        blocked("744", Diag.Outcome.STOP);
        blocked("18DADEF1", Diag.Outcome.STOP);
    }

    @Test public void notWhenUnseenFaultAppears() throws Exception {
        List<Dtc> shown = diag.read(ecu("744")).dtcs;
        sim.setFaults("744", "A4861928" + "A4E90228");
        assertEquals(Diag.Outcome.NOT_SENT, diag.clear(ecu("744"), shown, true).outcome);
        assertEquals(0, clears());
    }

    @Test public void activeSafetyFaultStays() throws Exception { blocked("742", Diag.Outcome.NOT_SENT); }

    @Test public void conditionsNotMetIsFinal() throws Exception {
        sim.refuse = 0x22;
        assertEquals(Diag.Outcome.REFUSED, clear("745").outcome);
        assertEquals(1, clears());
        assertFalse(sim.bus.contains("745:1003"));
    }

    @Test public void noSessionOnSafetySystemsWhileReading() throws Exception {
        sim.sessionOnly = true;
        diag.sessions = true;
        for (Ecu e : Ecu.all()) diag.read(e);
        for (Ecu e : Ecu.all()) if (e.group == Ecu.Group.SAFETY) assertFalse(sim.bus.contains(e.tx + ":1003"));
        assertTrue(sim.bus.contains("745:1003"));
    }

    @Test public void onlyWhitelistedRequests() throws Exception {
        elm.select(ecu("745"));
        for (String bad : new String[] {"1002", "1101", "010D", "2EF190", "31010203", "2701", "14FFFF", "04", "1902af"})
            try { elm.request(bad); fail(bad); } catch (IllegalArgumentException expected) { }
        try { elm.request("14FFFFFF"); fail(); } catch (IllegalStateException expected) { }
        assertTrue(sim.bus.isEmpty());
    }

    @Test public void headlineDoesNotOverpromise() throws Exception {
        List<Diag.Result> l = new ArrayList<Diag.Result>();
        l.add(diag.read(ecu("743")));
        assertEquals("No faults in 1 module", Report.headline(l));
        assertTrue(Report.allClean(l));
        assertEquals("", Report.gaps(l, 1));
        sim.setFaults("73F", null);
        l.add(diag.read(ecu("73F")));                         // does not answer
        assertEquals("No faults in 1 of 2 modules", Report.headline(l));
        assertFalse(Report.allClean(l));
        sim.sessionOnly = true;
        l.add(diag.read(ecu("745")));                         // refuses
        sim.sessionOnly = false;
        l.add(diag.read(ecu("744")));
        assertEquals("1 fault in 1 module, 1 module without faults", Report.headline(l));
        assertEquals("1 without response, 1 not readable, 30 not queried", Report.gaps(l, 34));
        assertEquals("No module read", Report.headline(l.subList(1, 2)));
    }

    private static final Diag.Progress ALL = new Diag.Progress() {
        @Override public void at(int i, Ecu e) { }
        @Override public boolean cancelled() { return false; }
    };

    @Test public void shortBusErrorsDoNotStopTheScan() throws Exception {
        sim.busErrors = 2;
        assertEquals(3, diag.read(ecu("745")).dtcs.size());
        sim.busErrors = 4;                                    // one module fails, the rest carries on
        List<Diag.Result> l = diag.scan(Ecu.all(), ALL);
        assertEquals(Ecu.all().size(), l.size());
        assertEquals(Diag.State.ERROR, l.get(0).state);
        assertEquals(Diag.State.OK, l.get(1).state);
    }

    @Test public void hangingAdapterIsResetWhileReading() throws Exception {
        sim.hangs = 1;
        List<Diag.Result> l = diag.scan(Ecu.all(), ALL);
        assertEquals(Ecu.all().size(), l.size());
        assertEquals(2, l.get(0).dtcs.size());
    }

    @Test public void partialResultsSurviveAnAbort() throws Exception {
        final int[] n = {0};
        SimTransport t = new SimTransport(0) {
            @Override public void write(byte[] d) {
                if (new String(d).startsWith("1902") && ++n[0] > 5) hangs = 1;
                super.write(d);
            }
        };
        Elm e = new Elm(t);
        e.open();
        List<Diag.Result> out = new ArrayList<Diag.Result>();
        try { new Diag(e).scan(Ecu.all(), ALL, out); fail(); } catch (Elm.Timeout expected) { }
        assertEquals(5, out.size());
        assertEquals("22 not queried", Report.gaps(out, 27));
    }

    @Test public void restartWhileReadingIsRecovered() throws Exception {
        final int[] n = {0};
        SimTransport t = new SimTransport(0) {
            @Override public void write(byte[] d) {
                if (new String(d).startsWith("1902") && ++n[0] == 3) { restart(); return; }
                super.write(d);
            }
        };
        Elm e = new Elm(t);
        e.open();
        assertEquals(27, new Diag(e).scan(Ecu.all(), ALL).size());
        for (String b : t.bus) assertFalse(b, b.startsWith("BROADCAST"));
    }

    /** Module first reports "response pending" when reading and clearing, then takes a long time. */
    @Test public void slowModuleGetsTheLongWaitForClearing() throws Exception {
        final String[] st = {""};
        final List<String> clearWait = new ArrayList<String>();
        final int[] reads = {0};
        SimTransport t = new SimTransport(0) {
            @Override public void write(byte[] d) {
                String c = new String(d).trim();
                if (c.startsWith("ATST")) st[0] = c;
                if (c.startsWith("14")) clearWait.add(st[0]);
                if (c.equals("1902AF") && reads[0]++ == 2) { emit("764037F1978AAAAAAAA\r\r>"); return; }
                super.write(d);
            }
        };
        Elm e = new Elm(t);
        e.open();
        Diag g = new Diag(e);
        List<Dtc> shown = g.read(ecu("744")).dtcs;
        assertEquals(Diag.Outcome.CLEARED, g.clear(ecu("744"), shown, true).outcome);
        assertTrue(reads[0] > 3);
        assertEquals(Arrays.asList("ATSTFF"), clearWait);
    }

    @Test public void busErrorWhileClearingIsNotRepeated() throws Exception {
        List<Dtc> shown = diag.read(ecu("744")).dtcs;
        final int[] sent = {0};
        SimTransport t = new SimTransport(0) {
            @Override public void write(byte[] d) {
                if (new String(d).startsWith("14")) { sent[0]++; busErrors = 1; }
                super.write(d);
            }
        };
        Elm e = new Elm(t);
        e.open();
        Diag.ClearResult c = new Diag(e).clear(ecu("744"), shown, true);
        assertEquals(Diag.Outcome.REFUSED, c.outcome);
        assertTrue(c.message.contains("Bus error"));
        assertEquals(1, sent[0]);
        assertEquals(1, c.after.dtcs.size());
    }

    /** Real responses of a Megane E-Tech from a DDT4ALL log. */
    @Test public void realAnswers() throws Exception {
        List<byte[]> l = IsoTp.parse(Arrays.asList("764100B590239A4A514", "7642128A4EE02280000"), "764");
        assertEquals(1, l.size());
        assertEquals(11, l.get(0).length);
        l = IsoTp.parse(Arrays.asList("18DAF1DA037F1978AAAAAAAA", "18DAF1DA10135902FFE37094",
                "18DAF1DA2124C1A587240AA6", "18DAF1DA22236512A80865AA"), "18DAF1DA");
        assertEquals(2, l.size());
        assertEquals(19, l.get(1).length);
        sim.setFaults("18DADAF1", "E3709424" + "C1A58724" + "0AA62365" + "12A80865");
        List<Dtc> d = diag.read(ecu("18DADAF1")).dtcs;
        assertEquals("U2370-94", d.get(0).text());
        assertEquals("U01A5-87", d.get(1).text());
        assertEquals("P0AA6-23", d.get(2).text());
        assertTrue(d.get(2).active());
        assertEquals("P12A8-08", d.get(3).text());
    }

    /** Real responses of a Megane E-Tech from a log of this app. */
    @Test public void realAnswersFromTheApp() throws Exception {
        List<byte[]> l = IsoTp.parse(Arrays.asList("765101B590219AF7002", "7652108574421085741",
                "7652221085742210857", "76523432108DC050808"), "765");
        assertEquals(27, l.get(0).length);
        l = IsoTp.parse(Arrays.asList("18DAF1DB100B5902FF1B0117", "18DAF1DB21681B206128AAAA"), "18DAF1DB");
        assertEquals(11, l.get(0).length);
        l = IsoTp.parse(Arrays.asList("735037F1978", "7350759022B65829728"), "735");
        assertEquals(2, l.size());
        assertEquals("C2582-97", new Dtc(0x658297, 0x28).text());
        assertEquals("B2E06-14", new Dtc(0xAE0614, 0x0B).text());
    }

    @Test public void equipmentIsOnlyAskedWhenChosen() throws Exception {
        assertEquals(27, Ecu.with(java.util.EnumSet.noneOf(Ecu.Option.class)).size());
        diag.scan(Ecu.with(java.util.EnumSet.noneOf(Ecu.Option.class)), ALL);
        for (String s : sim.bus) assertFalse(s, s.matches("(74F|7B7|73D|7D4):.*"));
        List<Ecu> l = Ecu.with(java.util.EnumSet.of(Ecu.Option.BLIND_SPOT));
        assertEquals(29, l.size());
        List<Diag.Result> x = diag.scan(l, ALL);
        assertEquals("73D", x.get(27).ecu.tx);
        assertEquals("7D4", x.get(28).ecu.tx);
        assertEquals(1, x.get(28).dtcs.size());
        assertEquals(31, Ecu.with(java.util.EnumSet.allOf(Ecu.Option.class)).size());
        assertEquals(Diag.Outcome.CLEARED, diag.clear(l.get(28), x.get(28).dtcs, true).outcome);
    }

    /** Drive and battery, 7 faults in 3 of 7 modules. */
    @Test public void headlineCountsOnlyFaultyModules() throws Exception {
        sim.setFaults("18DADAF1", "E3709424" + "C1A58724" + "16056324" + "12A80865");
        sim.setFaults("18DADBF1", "1B011768" + "1B206128");
        sim.setFaults("18DADCF1", "E1436128");
        for (String tx : new String[] {"18DADDF1", "18DADEF1"}) sim.setFaults(tx, "");
        List<Diag.Result> l = diag.scan(Ecu.all().subList(0, 7), ALL);
        assertEquals("7 faults in 3 modules, 4 modules without faults", Report.headline(l));
        assertEquals("2 faults in 1 module", Report.headline(l.subList(1, 2)));
        assertEquals("No faults in 4 modules", Report.headline(l.subList(3, 7)));
    }

    @Test public void everyTextIsTranslated() throws Exception {
        List<Ecu> ecus = Ecu.with(java.util.EnumSet.allOf(Ecu.Option.class));
        for (Ecu e : ecus) assertTrue(e.name(), Lang.has(e.name()));
        for (Ecu.Option o : Ecu.Option.values()) assertTrue(o.label(), Lang.has(o.label()));
        for (int i = 0; i < 256; i++) assertTrue(new Dtc(i, 8).failureType(), Lang.has(new Dtc(i, 8).failureType()));
        int known = 0;
        for (int i = 0; i < 0x10000; i++) {
            String s = new Dtc(i << 8, 8).description();
            if (s != null) { known++; assertTrue(s, Lang.has(s)); }
        }
        assertEquals(64, known);
        // Every literal passed to t(...) in the source code needs an entry in the table.
        int n = 0;
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("\\bt\\(\"((?:\\\\.|[^\"\\\\])*)\"\\)");
        String dir = "src/main/java/io/github/db_ev/meganedtc/";
        if (!new java.io.File(dir).isDirectory()) dir = "app/" + dir;
        for (String sub : new String[] {"", "core/", "io/"}) for (java.io.File f : new java.io.File(dir + sub).listFiles()) {
            if (!f.getName().endsWith(".java") || f.getName().equals("Lang.java")) continue;
            String src = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            assertFalse(f.getName(), src.matches("(?s).*[\u00e4\u00f6\u00fc\u00df\u00c4\u00d6\u00dc].*"));
            java.util.regex.Matcher m = p.matcher(src);
            while (m.find()) { n++; assertTrue(m.group(1), Lang.has(m.group(1).replace("\\n", "\n"))); }
        }
        assertTrue(n > 100);
    }

    @Test public void languageCanBeSwitched() throws Exception {
        List<Diag.Result> l = diag.scan(Ecu.all(), ALL);
        String en = Report.text("2026-01-01 12:00", elm, l, l.size());
        assertTrue(en, en.contains("faults in"));
        for (String code : new String[] {"de", "fr"}) {
            Lang.set(code);
            String s = Report.text("2026-01-01 12:00", elm, l, l.size());
            assertFalse(s, s.contains("faults") || s.contains("module"));
            assertEquals(en.split("\n").length, s.split("\n").length);
        }
    }

    @Test public void languageButtonGoesThroughAllLanguages() {
        assertEquals("Deutsch", Lang.other());
        Lang.next();
        assertEquals("de", Lang.code());
        assertEquals("Français", Lang.other());
        Lang.next();
        assertEquals("fr", Lang.code());
        assertEquals("Annuler", Lang.t("Cancel"));
        assertEquals("English", Lang.other());
        Lang.next();
        assertEquals("en", Lang.code());
        Lang.set("fr");
        Lang.set("it");                                      // not available: English
        assertEquals("en", Lang.code());
    }

    @Test public void addressesAreUnambiguous() {
        assertEquals(27, Ecu.all().size());
        List<String> seen = new ArrayList<String>();
        for (Ecu e : Ecu.with(java.util.EnumSet.allOf(Ecu.Option.class))) for (String id : new String[] {e.tx, e.rx}) {
            assertFalse(id, seen.contains(id));
            assertTrue(id, id.matches("7[0-9A-F]{2}|18DA[0-9A-F]{2}F1|18DAF1[0-9A-F]{2}"));
            assertFalse(id, id.equals("7DF"));
            seen.add(id);
        }
    }

    /** Random disturbances: lost or corrupted characters and adapter restarts at any point. */
    @Test public void neverClearsAnythingElseUnderFaults() throws Exception {
        final java.util.List<String> ok = Arrays.asList("1902AF", "1902FF", "1003", "1001", "14FFFFFF");
        int cleared = 0, aborted = 0, restarts = 0;
        int from = Integer.getInteger("from", 0), count = Integer.getInteger("count", 20000);
        for (int seed = from; seed < from + count; seed++) {
            final java.util.Random r = new java.util.Random(seed);
            final double rate = seed % 4 == 0 ? 0 : 0.0015;
            final int restartAt = seed % 4 < 2 ? 10 + r.nextInt(110) : -1;
            final boolean dropSend = seed % 4 == 3;
            final int[] n = {0};
            SimTransport s = new SimTransport(0) {
                @Override protected void emit(String t) {
                    StringBuilder b = new StringBuilder();
                    for (char c : t.toCharArray()) {
                        if (r.nextDouble() < rate) { if (r.nextBoolean()) b.append((char) (32 + r.nextInt(90))); }
                        else b.append(c);
                    }
                    super.emit(b.toString());
                }
                @Override public int read(long ms) {
                    // restart between two commands: the message is waiting before the next send
                    if (ms == 0 && out.isEmpty() && n[0]++ == restartAt) restart();
                    return super.read(ms);
                }
                @Override public void write(byte[] d) {
                    if (dropSend && r.nextDouble() < 0.01) {
                        int k = r.nextInt(d.length);
                        byte[] x = new byte[d.length - 1];
                        System.arraycopy(d, 0, x, 0, k);
                        System.arraycopy(d, k + 1, x, k, x.length - k);
                        d = x;
                    }
                    super.write(d);
                }
            };
            String target = new String[] {"744", "745", "18DADEF1", "18DADAF1"}[r.nextInt(4)];
            try {
                Elm e = new Elm(s);
                e.open();
                Diag d = new Diag(e);
                List<Dtc> shown = d.read(ecu(target)).dtcs;
                if (d.clear(ecu(target), shown, true).outcome == Diag.Outcome.CLEARED) cleared++;
            } catch (java.io.IOException x) {
                aborted++;
                if (x instanceof Elm.Restarted) restarts++;
            }
            for (String b : s.bus) {
                String id = b.substring(0, b.indexOf(':')), data = b.substring(b.indexOf(':') + 1);
                if (data.startsWith("14")) assertEquals("Seed " + seed, target, id);
                if (!dropSend) assertTrue("Seed " + seed + " " + b, ok.contains(data));
                assertFalse("Seed " + seed + " " + b, data.matches("(1002|11|27|28|2E|2F|31|34|36|3D|85|04).*"));
            }
            for (String tx : new String[] {"752", "742", "7CA", "18DADDF1"})
                assertFalse("Seed " + seed, s.faults(tx).isEmpty());
        }
        System.out.println("Fault test: cleared " + cleared + ", aborted " + aborted + ", restarts detected " + restarts);
        assertTrue(cleared > count / 10 && restarts > count / 10);
    }
}
