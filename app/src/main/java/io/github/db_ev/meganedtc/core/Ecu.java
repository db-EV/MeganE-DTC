package io.github.db_ev.meganedtc.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** A control module with its CAN addresses (request / response). */
public final class Ecu {
    public enum Group { DRIVE, BODY, SAFETY }

    private final String name;
    public final String tx, rx;
    public final Group group;

    /** Private: the app can only send to the fixed addresses from all() and Option. */
    private Ecu(String name, String tx, String rx, Group group) {
        this.name = name; this.tx = tx; this.rx = rx; this.group = group;
    }

    public String name() { return Lang.t(name); }

    public boolean is29() { return tx.length() == 8; }

    private static Ecu e29(String name, String a, Group g) {
        return new Ecu(name, "18DA" + a + "F1", "18DAF1" + a, g);
    }

    /**
     * Addresses: ddt4all (project XCB = Megane E-Tech) and Open Ariya (same platform, CMF-EV).
     * Contains exactly the modules that answered on one Megane E-Tech. Not installed in that car:
     * head-up display, wireless charging, tailgate; also the equipment listed under Option.
     * openR (747) is installed but does not answer here.
     * A search at 27 more addresses from the Megane table (e.g. parking brake 755, tyre pressure 758,
     * audio amplifier 782, pedestrian protection 70A) got no answer in that car.
     */
    public static List<Ecu> all() {
        List<Ecu> l = new ArrayList<Ecu>();
        l.add(e29("Vehicle control (EVC/VCM)", "DA", Group.DRIVE));
        l.add(e29("High-voltage battery (LBC)", "DB", Group.DRIVE));
        l.add(e29("High-voltage battery 2 (LBC2)", "DC", Group.DRIVE));
        l.add(e29("DC/DC converter", "DD", Group.DRIVE));
        l.add(e29("On-board charger (OBC)", "DE", Group.DRIVE));
        l.add(e29("Motor inverter (INV)", "DF", Group.DRIVE));
        l.add(e29("Heat pump / A/C (HVAC 2)", "98", Group.DRIVE));

        l.add(e29("Security gateway (S-GW4)", "D4", Group.SAFETY));
        l.add(new Ecu("Body control (BCM/UCH)", "745", "765", Group.BODY));
        l.add(new Ecu("Instrument cluster", "743", "763", Group.BODY));
        l.add(new Ecu("Climate control panel", "744", "764", Group.BODY));
        l.add(new Ecu("Power distribution (IPDM/USM)", "74D", "76D", Group.BODY));
        l.add(new Ecu("Chassis control (IDM)", "70C", "700", Group.SAFETY));
        l.add(new Ecu("Gear selector (SCU)", "79D", "7BD", Group.SAFETY));
        l.add(new Ecu("Key / hands-free", "799", "7B9", Group.BODY));
        l.add(new Ecu("Multimedia interface (MIU)", "714", "734", Group.BODY));
        l.add(new Ecu("Telematics (IVC/TCU)", "7CA", "7DA", Group.BODY));
        l.add(new Ecu("Charge port PLC", "7D8", "7C8", Group.BODY));
        l.add(new Ecu("Pedestrian warning sound (VSP)", "73F", "761", Group.BODY));
        l.add(new Ecu("Parking sensors", "74E", "76E", Group.BODY));

        l.add(e29("Brakes ABS/ESP", "2D", Group.SAFETY));
        l.add(e29("Brake booster (E-ACT)", "E2", Group.SAFETY));
        l.add(new Ecu("Steering (EPS)", "742", "762", Group.SAFETY));
        l.add(new Ecu("Airbag (SRS)", "752", "772", Group.SAFETY));
        l.add(new Ecu("Front radar", "723", "735", Group.SAFETY));
        l.add(new Ecu("Front camera", "7DC", "7DD", Group.SAFETY));
        l.add(new Ecu("Driver assistance (ADAS)", "7C3", "7C9", Group.SAFETY));
        return l;
    }

    /** Optional equipment: only queried if the user has ticked it. */
    public enum Option {
        SEATS("Power seat adjustment",
                new Ecu("Seat adjustment", "74F", "76F", Group.BODY)),
        CAMERA("Surround view camera",
                new Ecu("Surround view camera (AVM)", "7B7", "7BA", Group.BODY)),
        BLIND_SPOT("Blind spot warning (left and right radar)",
                new Ecu("Blind spot radar left", "73D", "73E", Group.SAFETY),
                new Ecu("Blind spot radar right", "7D4", "7D5", Group.SAFETY));

        private final String label;
        public final List<Ecu> ecus;

        Option(String label, Ecu... ecus) {
            this.label = label;
            this.ecus = Collections.unmodifiableList(Arrays.asList(ecus));
        }

        public String label() { return Lang.t(label); }
    }

    /** Base list plus ticked equipment. */
    public static List<Ecu> with(Collection<Option> options) {
        List<Ecu> l = all();
        for (Option o : Option.values()) if (options.contains(o)) l.addAll(o.ecus);
        return l;
    }
}
