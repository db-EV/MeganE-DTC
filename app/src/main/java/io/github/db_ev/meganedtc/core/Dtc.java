package io.github.db_ev.meganedtc.core;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** A fault code as per ISO 14229 / SAE J2012: two bytes code, one byte failure type, one status byte. */
public final class Dtc {
    public final int code;      // 3 bytes
    public final int status;

    public Dtc(int code, int status) { this.code = code & 0xFFFFFF; this.status = status & 0xFF; }

    /** e.g. "P0AA6-00" */
    public String text() { return shortText() + String.format(Locale.ROOT, "-%02X", code & 0xFF); }

    /** e.g. "P0AA6" */
    public String shortText() {
        int hi = code >> 8;
        return String.format(Locale.ROOT, "%c%04X", "PCBU".charAt(hi >> 14), hi & 0x3FFF);
    }

    public boolean active() { return (status & 0x01) != 0; }
    public boolean pending() { return (status & 0x04) != 0; }
    public boolean confirmed() { return (status & 0x08) != 0; }
    public boolean warningLamp() { return (status & 0x80) != 0; }

    public String state() {
        if (active()) return t("Active");
        if (confirmed()) return t("Stored");
        if (pending()) return t("Pending");
        return t("Occurred earlier");
    }

    public String failureType() {
        String s = FTB.get(code & 0xFF);
        return s != null ? Lang.t(s) : t("Failure type not standardised");
    }

    /** Plain text for some standardized codes only; Renault's own texts are not freely available. */
    public String description() {
        String s = KNOWN.get(shortText());
        return s != null ? Lang.t(s) : null;
    }

    private static final Map<Integer, String> FTB = new HashMap<Integer, String>();
    private static final Map<String, String> KNOWN = new HashMap<String, String>();

    private static void f(int k, String v) { FTB.put(k, v); }

    static {
        f(0x00, "no further information"); f(0x01, "general electrical failure");
        f(0x02, "general signal failure"); f(0x04, "internal system failure");
        f(0x05, "programming failure"); f(0x06, "algorithm failure");
        f(0x07, "mechanical failure"); f(0x08, "bus signal/message failure");
        f(0x09, "component failure");
        f(0x11, "short to ground"); f(0x12, "short to battery");
        f(0x13, "open circuit"); f(0x14, "short to ground or open circuit");
        f(0x15, "short to battery or open circuit"); f(0x16, "voltage too low");
        f(0x17, "voltage too high"); f(0x18, "current too low"); f(0x19, "current too high");
        f(0x1A, "resistance too low"); f(0x1B, "resistance too high");
        f(0x1C, "voltage out of range"); f(0x1D, "current out of range");
        f(0x1E, "resistance out of range"); f(0x1F, "intermittent circuit failure");
        f(0x21, "signal amplitude too small"); f(0x22, "signal amplitude too large");
        f(0x23, "signal stuck low"); f(0x24, "signal stuck high");
        f(0x25, "signal waveform failure"); f(0x26, "signal changes too slowly");
        f(0x27, "signal changes too fast"); f(0x28, "signal bias out of range");
        f(0x29, "signal invalid"); f(0x2A, "signal stuck in range");
        f(0x2F, "signal erratic"); f(0x31, "no signal");
        f(0x36, "frequency too low"); f(0x37, "frequency too high"); f(0x38, "frequency incorrect");
        f(0x41, "checksum failure"); f(0x42, "memory failure"); f(0x43, "special memory failure");
        f(0x44, "data memory failure"); f(0x45, "program memory failure");
        f(0x46, "calibration memory failure"); f(0x47, "watchdog/safety processor");
        f(0x48, "software supervision"); f(0x49, "internal electronic failure");
        f(0x4A, "incorrect component installed"); f(0x4B, "overtemperature");
        f(0x51, "not programmed"); f(0x52, "not activated"); f(0x53, "deactivated");
        f(0x54, "calibration missing"); f(0x55, "not configured");
        f(0x56, "configuration invalid"); f(0x57, "software invalid/incompatible");
        f(0x61, "signal calculation failure"); f(0x62, "signal comparison failure");
        f(0x63, "protection function timeout"); f(0x64, "signal implausible");
        f(0x65, "too few signal transitions"); f(0x66, "too many signal transitions");
        f(0x67, "signal incorrect after event"); f(0x68, "event information");
        f(0x71, "actuator stuck"); f(0x72, "actuator stuck open"); f(0x73, "actuator stuck closed");
        f(0x74, "actuator slipping"); f(0x75, "emergency position not reachable");
        f(0x76, "wrong mounting position"); f(0x77, "commanded position not reachable");
        f(0x78, "alignment incorrect"); f(0x79, "mechanical linkage failure");
        f(0x7A, "leak"); f(0x7B, "fluid level too low");
        f(0x81, "invalid data received"); f(0x82, "message counter incorrect");
        f(0x83, "message protection value incorrect"); f(0x84, "signal below allowed range");
        f(0x85, "signal above allowed range"); f(0x86, "signal invalid");
        f(0x87, "message missing"); f(0x88, "bus off"); f(0x8F, "erratic bus failure");
        f(0x91, "parametric deviation"); f(0x92, "performance or function incorrect");
        f(0x93, "no operation"); f(0x94, "unexpected operation"); f(0x95, "incorrectly assembled");
        f(0x96, "internal component failure"); f(0x97, "operation obstructed"); f(0x98, "component overtemperature");

        // Meaning as per SAE J2012, in our own words.
        KNOWN.put("P0562", "12 V system voltage too low");
        KNOWN.put("P0563", "12 V system voltage too high");
        KNOWN.put("P0A05", "Motor electronics coolant pump: control circuit");
        KNOWN.put("P0A08", "DC/DC converter: status circuit");
        KNOWN.put("P0A0A", "High-voltage interlock circuit");
        KNOWN.put("P0A0C", "High-voltage interlock circuit: signal low");
        KNOWN.put("P0A0D", "High-voltage interlock circuit: signal high");
        KNOWN.put("P0A1B", "Drive motor control module");
        KNOWN.put("P0A1F", "Battery control module");
        KNOWN.put("P0A2F", "Drive motor overheated");
        KNOWN.put("P0A3C", "Drive motor inverter overheated");
        KNOWN.put("P0A3F", "Drive motor position sensor: circuit");
        KNOWN.put("P0A78", "Drive motor inverter: performance");
        KNOWN.put("P0A7C", "Motor electronics overheated");
        KNOWN.put("P0A7D", "High-voltage battery: state of charge low");
        KNOWN.put("P0A7E", "High-voltage battery overheated");
        KNOWN.put("P0A7F", "High-voltage battery: deterioration");
        KNOWN.put("P0A80", "High-voltage battery: replacement requested");
        KNOWN.put("P0A90", "Drive motor: performance");
        KNOWN.put("P0A93", "Inverter cooling system: performance");
        KNOWN.put("P0A94", "DC/DC converter: performance");
        KNOWN.put("P0A95", "High-voltage fuse");
        KNOWN.put("P0A9B", "High-voltage battery temperature sensor A: circuit");
        KNOWN.put("P0AA0", "High-voltage battery, positive contactor: circuit");
        KNOWN.put("P0AA1", "High-voltage battery, positive contactor: stuck closed");
        KNOWN.put("P0AA2", "High-voltage battery, positive contactor: stuck open");
        KNOWN.put("P0AA3", "High-voltage battery, negative contactor: circuit");
        KNOWN.put("P0AA4", "High-voltage battery, negative contactor: stuck closed");
        KNOWN.put("P0AA5", "High-voltage battery, negative contactor: stuck open");
        KNOWN.put("P0AA6", "Isolation fault in the high-voltage system");
        KNOWN.put("P0AA7", "High-voltage isolation sensor: circuit");
        KNOWN.put("P0ABF", "High-voltage battery current sensor: circuit");
        KNOWN.put("P0AE1", "High-voltage battery, precharge contactor: circuit");
        KNOWN.put("P0AE2", "High-voltage battery, precharge contactor: stuck closed");
        KNOWN.put("P0AFA", "High-voltage battery: voltage too low");
        KNOWN.put("P0AFB", "High-voltage battery: voltage too high");
        KNOWN.put("P0AFD", "High-voltage battery: temperature too low");
        KNOWN.put("U0001", "High-speed CAN bus");
        KNOWN.put("U0073", "Data bus A: module communication off");
        KNOWN.put("U0100", "Lost communication with powertrain control module");
        KNOWN.put("U0103", "Lost communication with gear selector");
        KNOWN.put("U0110", "Lost communication with drive motor control");
        KNOWN.put("U0111", "Lost communication with battery control");
        KNOWN.put("U0112", "Lost communication with battery control B");
        KNOWN.put("U0121", "Lost communication with ABS");
        KNOWN.put("U0122", "Lost communication with vehicle dynamics control");
        KNOWN.put("U0126", "Lost communication with steering angle sensor");
        KNOWN.put("U0127", "Lost communication with tyre pressure monitor");
        KNOWN.put("U0128", "Lost communication with parking brake");
        KNOWN.put("U0129", "Lost communication with brake system");
        KNOWN.put("U0131", "Lost communication with steering");
        KNOWN.put("U0140", "Lost communication with body control module");
        KNOWN.put("U0146", "Lost communication with gateway A");
        KNOWN.put("U0151", "Lost communication with airbag");
        KNOWN.put("U0155", "Lost communication with instrument cluster");
        KNOWN.put("U0159", "Lost communication with parking assistance");
        KNOWN.put("U0164", "Lost communication with climate control");
        KNOWN.put("U0167", "Lost communication with immobiliser");
        KNOWN.put("U0184", "Lost communication with radio");
        KNOWN.put("U0198", "Lost communication with telematics");
        KNOWN.put("U0212", "Lost communication with steering column module");
        KNOWN.put("U0235", "Lost communication with front distance sensor");
        KNOWN.put("U0293", "Lost communication with hybrid/electric powertrain control");
        KNOWN.put("U0298", "Lost communication with DC/DC converter");
    }
}
