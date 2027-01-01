package io.github.db_ev.meganedtc.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * English, German and French. The English text is the key: t("Disconnect") returns "Disconnect" or its translation.
 * To add a language, add a table like DE and one entry each in CODES, NAMES and TABLES. A text without a translation
 * stays English.
 */
public final class Lang {
    private Lang() {}

    private static final Map<String, String> DE = new HashMap<String, String>();
    private static final Map<String, String> FR = new HashMap<String, String>();

    /** Same order in all three; the button in the app goes through the languages in this order. */
    private static final String[] CODES = {"en", "de", "fr"};
    private static final String[] NAMES = {"English", "Deutsch", "Français"};
    private static final List<Map<String, String>> TABLES = Arrays.asList(Collections.<String, String>emptyMap(), DE, FR);

    private static volatile int current;

    public static String t(String en) {
        String s = TABLES.get(current).get(en);
        return s != null ? s : en;
    }

    /** Selects a language by its ISO 639 code; anything unknown becomes English. */
    public static void set(String code) { current = Math.max(0, Arrays.asList(CODES).indexOf(code)); }

    public static String code() { return CODES[current]; }

    private static int following() { return (current + 1) % CODES.length; }

    /** Switches to the next language. */
    public static void next() { current = following(); }

    /** Name of the language the user can switch to, written in that language. */
    public static String other() { return NAMES[following()]; }

    /** true if every language has this text. */
    static boolean has(String en) { return DE.containsKey(en) && FR.containsKey(en); }

    private static void e(String en, String de) { DE.put(en, de); }

    /** French puts a space before : and ?, and inside « »; it must not break there. */
    private static void f(String en, String fr) {
        FR.put(en, fr.replaceAll(" (?=[:?»])|(?<=«) ", "\u00a0"));
    }

    static {
        e("Not connected", "Nicht verbunden");
        e("Connected", "Verbunden");
        e("Before you start", "Bevor du anfängst");
        e("This is a private, unofficial app with no connection to Renault. You use it at your own risk.\n\n",
                "Das ist eine private, inoffizielle App ohne Verbindung zu Renault. Du nutzt sie auf eigene Gefahr.\n\n");
        e("• It is only meant for the fully electric Megane E-Tech.\n",
                "• Sie ist nur für den rein elektrischen Megane E-Tech gedacht.\n");
        e("• At the regular OBD port, the security gateway often lets little through.\n",
                "• An der normalen OBD-Buchse lässt das Security-Gateway oft wenig durch.\n");
        e("• Clearing does not fix the cause. With brake, steering, airbag or high-voltage faults, take the car to a workshop.\n",
                "• Löschen behebt keine Ursache. Mit Fehlern an Bremse, Lenkung, Airbag oder Hochvolt gehört das Auto in die Werkstatt.\n");
        e("• Unplug the adapter after use. It drains the 12 V battery, and others could connect to it.",
                "• Zieh den Adapter nach Gebrauch ab. Er belastet die 12-V-Batterie, und andere könnten sich mit ihm verbinden.");
        e("Got it", "Verstanden");
        e("Cancel", "Abbrechen");
        e("Connect adapter", "Adapter verbinden");
        e("Read all modules", "Alle Steuergeräte auslesen");
        e("Drivetrain and battery only", "Nur Antrieb und Batterie");
        e("Disconnect", "Trennen");
        e("Choose equipment", "Ausstattung wählen");
        e("Saved reports", "Gespeicherte Berichte");
        e("Demo: all values are made up.", "Demo: Alle Werte sind erfunden.");
        e("Share log", "Protokoll teilen");
        e("OBD log", "OBD-Protokoll");
        e(" · Notes", " · Hinweise");
        e("Only drivetrain and battery were read", "Nur Antrieb und Batterie abgefragt");
        e("Read on ", "Ausgelesen ");
        e(" more are in the report", " weitere stehen im Bericht");
        e("Clear faults", "Fehler löschen");
        e("Clear all comfort systems", "Komfortsysteme gemeinsam löschen");
        e("No faults", "Ohne Fehler");
        e("No response", "Keine Antwort");
        e("Share report", "Bericht teilen");
        e("Fault report", "Fehlerbericht");
        e("Close result", "Ergebnis schließen");
        e("Failure type: ", "Fehlerart: ");
        e("\nState: ", "\nZustand: ");
        e("\nTriggers a warning indicator", "\nLöst eine Warnanzeige aus");
        e("\nRaw value: %06X, status %02X", "\nRohwert: %06X, Status %02X");
        e("Close", "Schließen");
        e("Search the web", "Im Web suchen");
        e("Search", "Suche");
        e("Search text copied. Paste it into your browser.",
                "Suchtext kopiert. Füge ihn in deinem Browser ein.");
        e("Bluetooth: paired device", "Bluetooth: gekoppeltes Gerät");
        e("Bluetooth LE: scan", "Bluetooth LE: suchen");
        e("Wi-Fi adapter", "WLAN-Adapter");
        e("Demo without a car", "Demo ohne Auto");
        e("This device has no Bluetooth.", "Dieses Gerät hat kein Bluetooth.");
        e("Permission missing", "Berechtigung fehlt");
        e("Without this permission the app cannot find the adapter. ",
                "Ohne diese Berechtigung findet die App den Adapter nicht. ");
        e("You can allow it in the Android settings under Apps, MeganE DTC.",
                "Du kannst sie in den Android-Einstellungen unter Apps, MeganE DTC erlauben.");
        e("No paired device", "Kein gekoppeltes Gerät");
        e("Pair the adapter in the Android settings first ",
                "Kopple den Adapter zuerst in den Android-Einstellungen ");
        e("(PIN usually 1234 or 0000), or use the Bluetooth LE scan.",
                "(PIN meist 1234 oder 0000) oder nimm die Suche nach Bluetooth LE.");
        e("Paired devices", "Gekoppelte Geräte");
        e("Bluetooth LE is not ready.", "Bluetooth LE ist nicht bereit.");
        e("Scan failed (", "Suche fehlgeschlagen (");
        e("Looking for adapters …", "Suche Adapter …");
        e("Address of the Wi-Fi adapter", "Adresse des WLAN-Adapters");
        e("Connect", "Verbinden");
        e("Invalid address", "Adresse ungültig");
        e("Example: 192.168.0.10:35000", "Beispiel: 192.168.0.10:35000");
        e("Connecting to ", "Verbinde mit ");
        e("Connection failed", "Verbindung fehlgeschlagen");
        e(", 12 V supply ", ", Bordnetz ");
        e("What does your car have?", "Was hat dein Auto?");
        e("Save", "Speichern");
        e("Car ready?", "Auto bereit?");
        e("The car must be unlocked, stationary, in P and showing READY. It must not be charging.",
                "Das Auto muss entriegelt sein, stehen, in P sein und READY zeigen. Es darf nicht laden.");
        e("Read", "Auslesen");
        e("Reading faults …", "Lese Fehler …");
        e("Cancelled", "Abgebrochen");
        e("No module responds", "Kein Steuergerät antwortet");
        e("Switch the car to READY and try again. If nothing changes, ",
                "Schalte das Auto auf READY und versuche es noch einmal. Bleibt es dabei, ");
        e("the security gateway is probably blocking access. That is common at the regular OBD port. ",
                "sperrt vermutlich das Security-Gateway den Zugriff. An der normalen OBD-Buchse ist das üblich. ");
        e("“Share log” shows you the raw data.", "Unter „Protokoll teilen“ siehst du die Rohdaten.");
        e("Failed", "Fehlgeschlagen");
        e("\nThe report is saved on the phone first. Clearing does not fix the cause: ",
                "\nDer Bericht wird vorher auf dem Handy gespeichert. Löschen behebt keine Ursache: ");
        e("active faults come back, and the workshop loses clues.",
                "Aktive Fehler kommen zurück, und der Werkstatt fehlen danach Hinweise.");
        e("\n\nThe adapter does not measure the 12 V supply correctly. ",
                "\n\nDer Adapter misst die 12-V-Spannung nicht richtig. ");
        e("The app therefore cannot detect a weak battery: only clear while the car shows READY.",
                "Die App kann eine schwache Batterie deshalb nicht erkennen: Lösche nur, wenn das Auto READY zeigt.");
        e("\n\nCaution: this is a safety system. Only clear it once the cause has been fixed. ",
                "\n\nAchtung: Das ist ein Sicherheitssystem. Lösche hier nur, wenn die Ursache behoben ist. ");
        e("With brake, steering or airbag faults, take the car to a workshop.",
                "Mit Fehlern an Bremse, Lenkung oder Airbag gehört das Auto in die Werkstatt.");
        e("\n\nCaution: this belongs to the high-voltage drivetrain. A fault here can block charging or driving ",
                "\n\nAchtung: Das gehört zum Hochvolt-Antrieb. Ein Fehler kann hier Laden oder Fahren sperren, ");
        e("because something really is broken. Do not clear it if a warning light is on or an isolation fault is listed.",
                "weil wirklich etwas defekt ist. Lösche nicht, wenn eine Warnleuchte an ist oder ein Isolationsfehler dabeisteht.");
        e("The car is stationary, in P and showing READY", "Das Auto steht, ist in P und zeigt READY");
        e("Clear faults permanently?", "Fehler endgültig löschen?");
        e("Clear", "Löschen");
        e("Delete", "Löschen");
        e("Not cleared", "Nicht gelöscht");
        e("The report could not be saved: ", "Der Bericht ließ sich nicht speichern: ");
        e("Clearing faults …", "Lösche Fehler …");
        e(": result unclear, please read again\n", ": Ergebnis unklar, bitte neu auslesen\n");
        e("Result", "Ergebnis");
        e("Share old report", "Alten Bericht teilen");
        e("Report before clearing", "Bericht vor dem Löschen");
        e("cleared", "gelöscht");
        e("had no faults left", "hatte keine Fehler mehr");
        e("cleared, but ", "gelöscht, aber ");
        e("1 fault came", "1 Fehler kam");
        e(" faults came", " Fehler kamen");
        e(" back immediately", " sofort zurück");
        e("result unclear, please read again", "Ergebnis unklar, bitte neu auslesen");
        e("not cleared. ", "nicht gelöscht. ");
        e("No storage", "Kein Speicher");
        e("Delete all", "Alle löschen");
        e("This report cannot be read.", "Dieser Bericht ist nicht lesbar.");
        e("Delete report", "Bericht löschen");
        e("Share", "Teilen");
        e("Delete report?", "Bericht löschen?");
        e("Delete all ", "Alle ");
        e(" reports?", " Berichte löschen?");
        e("The report from ", "Der Bericht vom ");
        e(" will be", " wird");
        e("They will be", "Sie werden");
        e(" permanently deleted from the phone. Nothing changes in the car.",
                " endgültig vom Handy gelöscht. Am Auto ändert sich nichts.");
        e(" not deleted", " nicht gelöscht");
        e("Report deleted", "Bericht gelöscht");
        e("Reports deleted", "Berichte gelöscht");
        e("yyyy-MM-dd HH:mm", "dd.MM.yyyy HH:mm");
        e("Bus error, please read again", "Busfehler, bitte noch einmal auslesen");
        e("Incomplete response (", "Antwort unvollständig (");
        e("). The adapter is too weak for this.", "). Der Adapter ist dafür zu schwach.");
        e("Incomplete response", "Antwort unvollständig");
        e("Unexpected response", "Unerwartete Antwort");
        e("Not confirmed that the car is stationary.", "Nicht bestätigt, dass das Auto steht.");
        e("The 12 V supply is too low (", "Die 12-V-Spannung ist zu niedrig (");
        e(" V). If it drops while a module is writing, the module can lose data.",
                " V). Bricht sie beim Speichern ein, kann ein Steuergerät Daten verlieren.");
        e("The adapter does not address individual modules. ",
                "Der Adapter spricht nicht gezielt einzelne Steuergeräte an. ");
        e("Clearing with it would affect too many of them.", "Mit ihm würde das Löschen zu viele treffen.");
        e("There is a new fault (", "Es gibt einen neuen Fehler (");
        e("). Look at the list first.", "). Sieh dir die Liste erst an.");
        e(" is currently active. On safety systems the app only clears stored faults.",
                " ist gerade aktiv. An Sicherheitssystemen löscht die App nur gespeicherte Fehler.");
        e("No response to the clear command", "Keine Antwort auf den Löschbefehl");
        e("Corrupted response", "Antwort beschädigt");
        e("Bus error while sending, please try again", "Busfehler beim Senden, bitte noch einmal versuchen");
        e("Rejected", "Allgemein abgelehnt");
        e("Function not supported", "Funktion wird nicht unterstützt");
        e("Request not supported", "Anfrage wird nicht unterstützt");
        e("Module busy, please repeat", "Steuergerät beschäftigt, bitte wiederholen");
        e("Conditions not met (e.g. car moving, charging or not in READY)",
                "Bedingungen nicht erfüllt (z. B. Auto fährt, lädt oder READY fehlt)");
        e("Locked: security access required", "Gesperrt: Sicherheitszugang nötig");
        e("Locked: security gateway authentication required", "Gesperrt: Anmeldung am Security-Gateway nötig");
        e("Write error in the module", "Fehler beim Schreiben im Steuergerät");
        e("Module is still working", "Steuergerät arbeitet noch");
        e("Not allowed in this diagnostic session", "In dieser Diagnosesitzung nicht erlaubt");
        e("Rejected (code %02X)", "Abgelehnt (Code %02X)");
        e("Active", "Aktiv");
        e("Stored", "Gespeichert");
        e("Pending", "Vorläufig");
        e("Occurred earlier", "Früher aufgetreten");
        e("Failure type not standardised", "Fehlerart nicht genormt");
        e("no further information", "keine nähere Angabe");
        e("general electrical failure", "allgemeiner elektrischer Fehler");
        e("general signal failure", "allgemeiner Signalfehler");
        e("internal system failure", "interner Systemfehler");
        e("programming failure", "Programmierfehler");
        e("algorithm failure", "Fehler im Algorithmus");
        e("mechanical failure", "mechanischer Fehler");
        e("bus signal/message failure", "Fehler bei Bussignal/Botschaft");
        e("component failure", "Bauteilfehler");
        e("short to ground", "Kurzschluss nach Masse");
        e("short to battery", "Kurzschluss nach Plus");
        e("open circuit", "Unterbrechung");
        e("short to ground or open circuit", "Kurzschluss nach Masse oder Unterbrechung");
        e("short to battery or open circuit", "Kurzschluss nach Plus oder Unterbrechung");
        e("voltage too low", "Spannung zu niedrig");
        e("voltage too high", "Spannung zu hoch");
        e("current too low", "Strom zu niedrig");
        e("current too high", "Strom zu hoch");
        e("resistance too low", "Widerstand zu niedrig");
        e("resistance too high", "Widerstand zu hoch");
        e("voltage out of range", "Spannung außerhalb des Bereichs");
        e("current out of range", "Strom außerhalb des Bereichs");
        e("resistance out of range", "Widerstand außerhalb des Bereichs");
        e("intermittent circuit failure", "sporadischer Stromkreisfehler");
        e("signal amplitude too small", "Signalamplitude zu klein");
        e("signal amplitude too large", "Signalamplitude zu groß");
        e("signal stuck low", "Signal bleibt auf Low");
        e("signal stuck high", "Signal bleibt auf High");
        e("signal waveform failure", "Signalform fehlerhaft");
        e("signal changes too slowly", "Signal ändert sich zu langsam");
        e("signal changes too fast", "Signal ändert sich zu schnell");
        e("signal bias out of range", "Signal-Nullpunkt außerhalb des Bereichs");
        e("signal invalid", "Signal ungültig");
        e("signal stuck in range", "Signal bleibt im Bereich hängen");
        e("signal erratic", "Signal unregelmäßig");
        e("no signal", "kein Signal");
        e("frequency too low", "Frequenz zu niedrig");
        e("frequency too high", "Frequenz zu hoch");
        e("frequency incorrect", "Frequenz falsch");
        e("checksum failure", "Prüfsummenfehler");
        e("memory failure", "Speicherfehler");
        e("special memory failure", "Sonderspeicher fehlerhaft");
        e("data memory failure", "Datenspeicher fehlerhaft");
        e("program memory failure", "Programmspeicher fehlerhaft");
        e("calibration memory failure", "Kalibrierspeicher fehlerhaft");
        e("watchdog/safety processor", "Watchdog/Sicherheitsrechner");
        e("software supervision", "Softwareüberwachung");
        e("internal electronic failure", "interner Elektronikfehler");
        e("incorrect component installed", "falsches Bauteil verbaut");
        e("overtemperature", "Übertemperatur");
        e("not programmed", "nicht programmiert");
        e("not activated", "nicht aktiviert");
        e("deactivated", "deaktiviert");
        e("calibration missing", "Kalibrierung fehlt");
        e("not configured", "nicht konfiguriert");
        e("configuration invalid", "Konfiguration ungültig");
        e("software invalid/incompatible", "Software ungültig/inkompatibel");
        e("signal calculation failure", "Fehler bei Signalberechnung");
        e("signal comparison failure", "Signalvergleich fehlgeschlagen");
        e("protection function timeout", "Zeitüberschreitung Schutzfunktion");
        e("signal implausible", "Signal unplausibel");
        e("too few signal transitions", "zu wenige Signalwechsel");
        e("too many signal transitions", "zu viele Signalwechsel");
        e("signal incorrect after event", "Signal nach Ereignis falsch");
        e("event information", "Ereignisinformation");
        e("actuator stuck", "Stellglied hängt");
        e("actuator stuck open", "Stellglied hängt offen");
        e("actuator stuck closed", "Stellglied hängt geschlossen");
        e("actuator slipping", "Stellglied rutscht");
        e("emergency position not reachable", "Notposition nicht erreichbar");
        e("wrong mounting position", "falsche Einbaulage");
        e("commanded position not reachable", "Sollposition nicht erreichbar");
        e("alignment incorrect", "Justierung falsch");
        e("mechanical linkage failure", "mechanische Verbindung fehlerhaft");
        e("leak", "Leck");
        e("fluid level too low", "Füllstand zu niedrig");
        e("invalid data received", "ungültige Daten empfangen");
        e("message counter incorrect", "Botschaftszähler falsch");
        e("message protection value incorrect", "Botschafts-Prüfwert falsch");
        e("signal below allowed range", "Signal unter zulässigem Bereich");
        e("signal above allowed range", "Signal über zulässigem Bereich");
        e("message missing", "Botschaft fehlt");
        e("bus off", "Bus aus");
        e("erratic bus failure", "Busfehler unregelmäßig");
        e("parametric deviation", "Parameterabweichung");
        e("performance or function incorrect", "Leistung oder Funktion fehlerhaft");
        e("no operation", "keine Funktion");
        e("unexpected operation", "unerwartete Funktion");
        e("incorrectly assembled", "falsch montiert");
        e("internal component failure", "interner Bauteilfehler");
        e("operation obstructed", "Funktion blockiert");
        e("component overtemperature", "Übertemperatur Bauteil");
        e("12 V system voltage too low", "Bordnetzspannung (12 V) zu niedrig");
        e("12 V system voltage too high", "Bordnetzspannung (12 V) zu hoch");
        e("Isolation fault in the high-voltage system", "Isolationsfehler im Hochvoltsystem");
        e("Data bus A: module communication off", "Datenbus A: Steuergerätekommunikation aus");
        e("Lost communication with powertrain control module", "Keine Kommunikation mit Antriebssteuergerät");
        e("Lost communication with drive motor control", "Keine Kommunikation mit Elektromotorsteuerung");
        e("Lost communication with battery control", "Keine Kommunikation mit Batteriesteuerung");
        e("Lost communication with ABS", "Keine Kommunikation mit ABS");
        e("Lost communication with steering", "Keine Kommunikation mit Lenkung");
        e("Lost communication with body control module", "Keine Kommunikation mit Zentralelektronik");
        e("Lost communication with gateway A", "Keine Kommunikation mit Gateway A");
        e("Lost communication with airbag", "Keine Kommunikation mit Airbag");
        e("Lost communication with instrument cluster", "Keine Kommunikation mit Kombiinstrument");
        e("Lost communication with climate control", "Keine Kommunikation mit Klimasteuerung");
        e("Motor electronics coolant pump: control circuit", "Kühlmittelpumpe der Antriebselektronik: Ansteuerung");
        e("DC/DC converter: status circuit", "DC/DC-Wandler: Statusleitung");
        e("High-voltage interlock circuit", "Hochvolt-Sicherheitslinie (Interlock)");
        e("High-voltage interlock circuit: signal low", "Hochvolt-Sicherheitslinie (Interlock): Signal zu niedrig");
        e("High-voltage interlock circuit: signal high", "Hochvolt-Sicherheitslinie (Interlock): Signal zu hoch");
        e("Drive motor control module", "Steuergerät des Elektromotors");
        e("Battery control module", "Batteriesteuergerät");
        e("Drive motor overheated", "Elektromotor überhitzt");
        e("Drive motor inverter overheated", "Inverter des Elektromotors überhitzt");
        e("Drive motor position sensor: circuit", "Lagegeber des Elektromotors: Stromkreis");
        e("Drive motor inverter: performance", "Inverter des Elektromotors: Funktion fehlerhaft");
        e("Motor electronics overheated", "Antriebselektronik überhitzt");
        e("High-voltage battery: state of charge low", "Hochvoltbatterie: Ladezustand niedrig");
        e("High-voltage battery overheated", "Hochvoltbatterie überhitzt");
        e("High-voltage battery: deterioration", "Hochvoltbatterie: Alterung");
        e("High-voltage battery: replacement requested", "Hochvoltbatterie: Austausch angefordert");
        e("Drive motor: performance", "Elektromotor: Funktion fehlerhaft");
        e("Inverter cooling system: performance", "Inverterkühlung: Funktion fehlerhaft");
        e("DC/DC converter: performance", "DC/DC-Wandler: Funktion fehlerhaft");
        e("High-voltage fuse", "Hochvoltsicherung");
        e("High-voltage battery temperature sensor A: circuit", "Temperatursensor A der Hochvoltbatterie: Stromkreis");
        e("High-voltage battery, positive contactor: circuit", "Hochvoltbatterie, Plus-Schütz: Stromkreis");
        e("High-voltage battery, positive contactor: stuck closed", "Hochvoltbatterie, Plus-Schütz: klemmt geschlossen");
        e("High-voltage battery, positive contactor: stuck open", "Hochvoltbatterie, Plus-Schütz: klemmt offen");
        e("High-voltage battery, negative contactor: circuit", "Hochvoltbatterie, Minus-Schütz: Stromkreis");
        e("High-voltage battery, negative contactor: stuck closed", "Hochvoltbatterie, Minus-Schütz: klemmt geschlossen");
        e("High-voltage battery, negative contactor: stuck open", "Hochvoltbatterie, Minus-Schütz: klemmt offen");
        e("High-voltage isolation sensor: circuit", "Hochvolt-Isolationssensor: Stromkreis");
        e("High-voltage battery current sensor: circuit", "Stromsensor der Hochvoltbatterie: Stromkreis");
        e("High-voltage battery, precharge contactor: circuit", "Hochvoltbatterie, Vorladeschütz: Stromkreis");
        e("High-voltage battery, precharge contactor: stuck closed", "Hochvoltbatterie, Vorladeschütz: klemmt geschlossen");
        e("High-voltage battery: voltage too low", "Hochvoltbatterie: Spannung zu niedrig");
        e("High-voltage battery: voltage too high", "Hochvoltbatterie: Spannung zu hoch");
        e("High-voltage battery: temperature too low", "Hochvoltbatterie: Temperatur zu niedrig");
        e("High-speed CAN bus", "Highspeed-CAN-Bus");
        e("Lost communication with gear selector", "Keine Kommunikation mit Gangwahl");
        e("Lost communication with battery control B", "Keine Kommunikation mit Batteriesteuerung B");
        e("Lost communication with vehicle dynamics control", "Keine Kommunikation mit Fahrdynamikregelung");
        e("Lost communication with steering angle sensor", "Keine Kommunikation mit Lenkwinkelsensor");
        e("Lost communication with tyre pressure monitor", "Keine Kommunikation mit Reifendrucküberwachung");
        e("Lost communication with parking brake", "Keine Kommunikation mit Parkbremse");
        e("Lost communication with brake system", "Keine Kommunikation mit Bremssystem");
        e("Lost communication with parking assistance", "Keine Kommunikation mit Einparkhilfe");
        e("Lost communication with immobiliser", "Keine Kommunikation mit Wegfahrsperre");
        e("Lost communication with radio", "Keine Kommunikation mit Radio");
        e("Lost communication with telematics", "Keine Kommunikation mit Telematik");
        e("Lost communication with steering column module", "Keine Kommunikation mit Lenksäulenmodul");
        e("Lost communication with front distance sensor", "Keine Kommunikation mit vorderem Abstandssensor");
        e("Lost communication with hybrid/electric powertrain control", "Keine Kommunikation mit Hybrid-/Elektroantriebssteuerung");
        e("Lost communication with DC/DC converter", "Keine Kommunikation mit DC/DC-Wandler");
        e("Vehicle control (EVC/VCM)", "Fahrzeugsteuerung (EVC/VCM)");
        e("High-voltage battery (LBC)", "Hochvoltbatterie (LBC)");
        e("High-voltage battery 2 (LBC2)", "Hochvoltbatterie 2 (LBC2)");
        e("DC/DC converter", "DC/DC-Wandler");
        e("On-board charger (OBC)", "Bordladegerät (OBC)");
        e("Motor inverter (INV)", "Wechselrichter Motor (INV)");
        e("Heat pump / A/C (HVAC 2)", "Wärmepumpe / Klima (HVAC 2)");
        e("Security gateway (S-GW4)", "Security-Gateway (S-GW4)");
        e("Body control (BCM/UCH)", "Zentralelektronik (BCM/UCH)");
        e("Instrument cluster", "Kombiinstrument");
        e("Climate control panel", "Klimaanlage Bedienteil");
        e("Power distribution (IPDM/USM)", "Stromverteiler (IPDM/USM)");
        e("Chassis control (IDM)", "Fahrwerkssteuerung (IDM)");
        e("Gear selector (SCU)", "Wählhebel (SCU)");
        e("Key / hands-free", "Schlüssel / Hands-free");
        e("Multimedia interface (MIU)", "Multimedia-Schnittstelle (MIU)");
        e("Telematics (IVC/TCU)", "Telematik (IVC/TCU)");
        e("Charge port PLC", "Ladedose PLC");
        e("Pedestrian warning sound (VSP)", "Fußgängerwarnton (VSP)");
        e("Parking sensors", "Einparksensoren");
        e("Brakes ABS/ESP", "Bremse ABS/ESP");
        e("Brake booster (E-ACT)", "Bremskraftverstärker (E-ACT)");
        e("Steering (EPS)", "Lenkung (EPS)");
        e("Airbag (SRS)", "Airbag (SRS)");
        e("Front radar", "Frontradar");
        e("Front camera", "Frontkamera");
        e("Driver assistance (ADAS)", "Assistenzsysteme (ADAS)");
        e("Power seat adjustment", "Elektrische Sitzverstellung");
        e("Seat adjustment", "Sitzverstellung");
        e("Surround view camera", "Rundumkamera");
        e("Surround view camera (AVM)", "Rundumkamera (AVM)");
        e("Blind spot warning (left and right radar)", "Totwinkelwarner (Radar links und rechts)");
        e("Blind spot radar left", "Totwinkelradar links");
        e("Blind spot radar right", "Totwinkelradar rechts");
        e("Adapter does not respond to ", "Adapter antwortet nicht auf ");
        e("The adapter restarted in between. Check the plug and reconnect.",
                "Der Adapter hat zwischendurch neu gestartet. Prüfe den Stecker und verbinde neu.");
        e("The adapter keeps sending data. It is faulty or not an OBD adapter.",
                "Der Adapter sendet ununterbrochen Daten. Er ist defekt oder kein OBD-Adapter.");
        e("Adapter rejects ", "Adapter lehnt ");
        e(": ", " ab: ");
        e("not measurable (adapter shows ", "nicht messbar (Adapter zeigt ");
        e("adapter buffer full", "Adapterpuffer voll");
        e("transmission error", "Übertragungsfehler");
        e("The adapter cannot reach the CAN bus. Is the car in READY, and is the plug seated?",
                "Der Adapter erreicht den CAN-Bus nicht. Zeigt das Auto READY, und sitzt der Stecker?");
        e("corrupted frame", "Beschädigter Frame");
        e("frame lost", "Frame verloren");
        e("only ", "Nur ");
        e(" bytes received", " Byte empfangen");
        e("1 module", "1 Steuergerät");
        e(" modules", " Steuergeräten");
        e("No module read", "Kein Steuergerät ausgelesen");
        e("1 fault in ", "1 Fehler in ");
        e(" faults in ", " Fehler in ");
        e(", 1 module without faults", ", 1 Steuergerät ohne Fehler");
        e(" modules without faults", " Steuergeräte ohne Fehler");
        e(" of ", " von ");
        e("No faults in ", "Keine Fehler in ");
        e(" without response", " ohne Antwort");
        e(" not readable", " nicht lesbar");
        e(" not queried", " nicht abgefragt");
        e(" – fault report\n", " – Fehlerbericht\n");
        e("A fixed list of modules is read. openR (multimedia) is not included, and there may be more modules.\n\n",
                "Abgefragt wird eine feste Liste. openR (Multimedia) ist nicht dabei, weitere Steuergeräte sind möglich.\n\n");
        e("no faults", "keine Fehler");
        e("1 fault", "1 Fehler");
        e(" faults", " Fehler");
        e("\nNo response: ", "\nKeine Antwort: ");
        e("Demo (simulated)", "Demo (simuliert)");
        e("Connection to the adapter lost", "Verbindung zum Adapter verloren");
        e("Connection to the adapter closed", "Verbindung zum Adapter beendet");
        e("Disconnected", "Verbindung getrennt");
        e("Bluetooth is not ready", "Bluetooth ist nicht bereit");
        e("Adapter not reachable. Is it plugged in, and is no other OBD app connected?",
                "Adapter nicht erreichbar. Steckt er, und ist keine andere OBD-App verbunden?");
        e("Adapter reports no services", "Adapter meldet keine Dienste");
        e("Unknown Bluetooth LE adapter", "Unbekannter Bluetooth-LE-Adapter");
        e("Pairing with the adapter failed", "Kopplung mit dem Adapter fehlgeschlagen");
        e("Sending to the adapter failed", "Senden an den Adapter fehlgeschlagen");
        e("The adapter sends too much data", "Der Adapter sendet zu viele Daten");
        e("No adapter at ", "Kein Adapter unter ");
        e(". Is the phone on the adapter's Wi-Fi?", ". Ist das Handy im WLAN des Adapters?");
        e("Wi-Fi ", "WLAN ");
    }

    static {
        f("Not connected", "Non connecté");
        f("Connected", "Connecté");
        f("Before you start", "Avant de commencer");
        f("This is a private, unofficial app with no connection to Renault. You use it at your own risk.\n\n",
                "Cette app est privée et non officielle, sans aucun lien avec Renault. Vous l'utilisez à vos propres risques.\n\n");
        f("• It is only meant for the fully electric Megane E-Tech.\n",
                "• Elle est uniquement destinée à la Megane E-Tech 100 % électrique.\n");
        f("• At the regular OBD port, the security gateway often lets little through.\n",
                "• Sur la prise OBD normale, la passerelle de sécurité ne laisse souvent passer que peu de choses.\n");
        f("• Clearing does not fix the cause. With brake, steering, airbag or high-voltage faults, take the car to a workshop.\n",
                "• Effacer ne supprime pas la cause. En cas de défaut des freins, de la direction, de l'airbag ou de la haute tension, confiez la voiture à un garage.\n");
        f("• Unplug the adapter after use. It drains the 12 V battery, and others could connect to it.",
                "• Débranchez l'adaptateur après utilisation. Il décharge la batterie 12 V, et d'autres personnes pourraient s'y connecter.");
        f("Got it", "J'ai compris");
        f("Cancel", "Annuler");
        f("Connect adapter", "Connecter l'adaptateur");
        f("Read all modules", "Lire tous les calculateurs");
        f("Drivetrain and battery only", "Motorisation et batterie uniquement");
        f("Disconnect", "Déconnecter");
        f("Choose equipment", "Choisir l'équipement");
        f("Saved reports", "Rapports enregistrés");
        f("Demo: all values are made up.", "Démo : toutes les valeurs sont fictives.");
        f("Share log", "Partager le journal");
        f("OBD log", "Journal OBD");
        f(" · Notes", " · Remarques");
        f("Only drivetrain and battery were read", "Seules la motorisation et la batterie ont été lues");
        f("Read on ", "Lu le ");
        f(" more are in the report", " de plus dans le rapport");
        f("Clear faults", "Effacer les défauts");
        f("Clear all comfort systems", "Effacer tous les systèmes de confort");
        f("No faults", "Aucun défaut");
        f("No response", "Pas de réponse");
        f("Share report", "Partager le rapport");
        f("Fault report", "Rapport de défauts");
        f("Close result", "Fermer le résultat");
        f("Failure type: ", "Type de défaut : ");
        f("\nState: ", "\nÉtat : ");
        f("\nTriggers a warning indicator", "\nDéclenche un témoin d'alerte");
        f("\nRaw value: %06X, status %02X", "\nValeur brute : %06X, statut %02X");
        f("Close", "Fermer");
        f("Search the web", "Rechercher sur le Web");
        f("Search", "Recherche");
        f("Search text copied. Paste it into your browser.", "Texte de recherche copié. Collez-le dans votre navigateur.");
        f("Bluetooth: paired device", "Bluetooth : appareil associé");
        f("Bluetooth LE: scan", "Bluetooth LE : rechercher");
        f("Wi-Fi adapter", "Adaptateur Wi-Fi");
        f("Demo without a car", "Démo sans voiture");
        f("This device has no Bluetooth.", "Cet appareil n'a pas de Bluetooth.");
        f("Permission missing", "Autorisation manquante");
        f("Without this permission the app cannot find the adapter. ",
                "Sans cette autorisation, l'app ne peut pas trouver l'adaptateur. ");
        f("You can allow it in the Android settings under Apps, MeganE DTC.",
                "Vous pouvez l'accorder dans les paramètres Android, sous Applications, MeganE DTC.");
        f("No paired device", "Aucun appareil associé");
        f("Pair the adapter in the Android settings first ", "Associez d'abord l'adaptateur dans les paramètres Android ");
        f("(PIN usually 1234 or 0000), or use the Bluetooth LE scan.",
                "(code PIN généralement 1234 ou 0000), ou utilisez la recherche Bluetooth LE.");
        f("Paired devices", "Appareils associés");
        f("Bluetooth LE is not ready.", "Le Bluetooth LE n'est pas prêt.");
        f("Scan failed (", "Échec de la recherche (");
        f("Looking for adapters …", "Recherche d'adaptateurs …");
        f("Address of the Wi-Fi adapter", "Adresse de l'adaptateur Wi-Fi");
        f("Connect", "Connecter");
        f("Invalid address", "Adresse non valide");
        f("Example: 192.168.0.10:35000", "Exemple : 192.168.0.10:35000");
        f("Connecting to ", "Connexion à ");
        f("Connection failed", "Échec de la connexion");
        f(", 12 V supply ", ", alimentation 12 V : ");
        f("What does your car have?", "De quoi votre voiture est-elle équipée ?");
        f("Save", "Enregistrer");
        f("Car ready?", "Voiture prête ?");
        f("The car must be unlocked, stationary, in P and showing READY. It must not be charging.",
                "La voiture doit être déverrouillée, à l'arrêt, en P et afficher READY. Elle ne doit pas être en charge.");
        f("Read", "Lire");
        f("Reading faults …", "Lecture des défauts …");
        f("Cancelled", "Annulé");
        f("No module responds", "Aucun calculateur ne répond");
        f("Switch the car to READY and try again. If nothing changes, ",
                "Mettez la voiture en READY et réessayez. Si rien ne change, ");
        f("the security gateway is probably blocking access. That is common at the regular OBD port. ",
                "la passerelle de sécurité bloque probablement l'accès. C'est courant sur la prise OBD normale. ");
        f("“Share log” shows you the raw data.", "« Partager le journal » vous montre les données brutes.");
        f("Failed", "Échec");
        f("\nThe report is saved on the phone first. Clearing does not fix the cause: ",
                "\nLe rapport est d'abord enregistré sur le téléphone. Effacer ne supprime pas la cause : ");
        f("active faults come back, and the workshop loses clues.",
                "les défauts actifs reviennent, et le garage perd des indices.");
        f("\n\nThe adapter does not measure the 12 V supply correctly. ",
                "\n\nL'adaptateur ne mesure pas correctement l'alimentation 12 V. ");
        f("The app therefore cannot detect a weak battery: only clear while the car shows READY.",
                "L'app ne peut donc pas détecter une batterie faible : n'effacez que si la voiture affiche READY.");
        f("\n\nCaution: this is a safety system. Only clear it once the cause has been fixed. ",
                "\n\nAttention : il s'agit d'un système de sécurité. N'effacez qu'une fois la cause corrigée. ");
        f("With brake, steering or airbag faults, take the car to a workshop.",
                "En cas de défaut des freins, de la direction ou de l'airbag, confiez la voiture à un garage.");
        f("\n\nCaution: this belongs to the high-voltage drivetrain. A fault here can block charging or driving ",
                "\n\nAttention : ceci fait partie de la motorisation haute tension. Un défaut peut ici bloquer la charge ou la conduite ");
        f("because something really is broken. Do not clear it if a warning light is on or an isolation fault is listed.",
                "parce que quelque chose est réellement en panne. N'effacez pas si un témoin est allumé ou si un défaut d'isolement est affiché.");
        f("The car is stationary, in P and showing READY", "La voiture est à l'arrêt, en P et affiche READY");
        f("Clear faults permanently?", "Effacer définitivement les défauts ?");
        f("Clear", "Effacer");
        f("Delete", "Supprimer");
        f("Not cleared", "Défauts non effacés");
        f("The report could not be saved: ", "Le rapport n'a pas pu être enregistré : ");
        f("Clearing faults …", "Effacement des défauts …");
        f(": result unclear, please read again\n", " : résultat incertain, veuillez relire\n");
        f("Result", "Résultat");
        f("Share old report", "Partager l'ancien rapport");
        f("Report before clearing", "Rapport avant effacement");
        f("cleared", "défauts effacés");
        f("had no faults left", "n'avait plus de défaut");
        f("cleared, but ", "défauts effacés, mais ");
        f("1 fault came", "1 défaut est revenu");
        f(" faults came", " défauts sont revenus");
        f(" back immediately", " immédiatement");
        f("result unclear, please read again", "résultat incertain, veuillez relire");
        f("not cleared. ", "défauts non effacés. ");
        f("No storage", "Pas de stockage");
        f("Delete all", "Tout supprimer");
        f("This report cannot be read.", "Ce rapport est illisible.");
        f("Delete report", "Supprimer le rapport");
        f("Share", "Partager");
        f("Delete report?", "Supprimer le rapport ?");
        f("Delete all ", "Supprimer les ");
        f(" reports?", " rapports ?");
        f("The report from ", "Le rapport du ");
        f(" will be", " disparaîtra");
        f("They will be", "Ils disparaîtront");
        f(" permanently deleted from the phone. Nothing changes in the car.",
                " définitivement du téléphone. Rien ne change dans la voiture.");
        f(" not deleted", " non supprimé(s)");
        f("Report deleted", "Rapport supprimé");
        f("Reports deleted", "Rapports supprimés");
        f("yyyy-MM-dd HH:mm", "dd/MM/yyyy HH:mm");
        f("Bus error, please read again", "Erreur de bus, veuillez relire");
        f("Incomplete response (", "Réponse incomplète (");
        f("). The adapter is too weak for this.", "). L'adaptateur n'est pas assez performant pour cela.");
        f("Incomplete response", "Réponse incomplète");
        f("Unexpected response", "Réponse inattendue");
        f("Not confirmed that the car is stationary.", "L'arrêt de la voiture n'a pas été confirmé.");
        f("The 12 V supply is too low (", "L'alimentation 12 V est trop faible (");
        f(" V). If it drops while a module is writing, the module can lose data.",
                " V). Si elle chute pendant qu'un calculateur écrit, celui-ci peut perdre des données.");
        f("The adapter does not address individual modules. ",
                "L'adaptateur n'adresse pas les calculateurs individuellement. ");
        f("Clearing with it would affect too many of them.", "Un effacement avec lui en toucherait trop.");
        f("There is a new fault (", "Il y a un nouveau défaut (");
        f("). Look at the list first.", "). Consultez d'abord la liste.");
        f(" is currently active. On safety systems the app only clears stored faults.",
                " est actuellement actif. Sur les systèmes de sécurité, l'app n'efface que les défauts mémorisés.");
        f("No response to the clear command", "Pas de réponse à la commande d'effacement");
        f("Corrupted response", "Réponse corrompue");
        f("Bus error while sending, please try again", "Erreur de bus pendant l'envoi, veuillez réessayer");
        f("Rejected", "Refusé");
        f("Function not supported", "Fonction non prise en charge");
        f("Request not supported", "Requête non prise en charge");
        f("Module busy, please repeat", "Calculateur occupé, veuillez réessayer");
        f("Conditions not met (e.g. car moving, charging or not in READY)",
                "Conditions non remplies (p. ex. voiture en mouvement, en charge ou pas en READY)");
        f("Locked: security access required", "Verrouillé : accès de sécurité requis");
        f("Locked: security gateway authentication required",
                "Verrouillé : authentification auprès de la passerelle de sécurité requise");
        f("Write error in the module", "Erreur d'écriture dans le calculateur");
        f("Module is still working", "Le calculateur est encore occupé");
        f("Not allowed in this diagnostic session", "Non autorisé dans cette session de diagnostic");
        f("Rejected (code %02X)", "Refusé (code %02X)");
        f("Active", "Actif");
        f("Stored", "Mémorisé");
        f("Pending", "En attente");
        f("Occurred earlier", "Survenu précédemment");
        f("Failure type not standardised", "Type de défaut non normalisé");
        f("no further information", "pas d'autre information");
        f("general electrical failure", "défaut électrique général");
        f("general signal failure", "défaut général du signal");
        f("internal system failure", "défaut interne du système");
        f("programming failure", "erreur de programmation");
        f("algorithm failure", "erreur d'algorithme");
        f("mechanical failure", "défaut mécanique");
        f("bus signal/message failure", "défaut de signal/message du bus");
        f("component failure", "défaut du composant");
        f("short to ground", "court-circuit à la masse");
        f("short to battery", "court-circuit au plus batterie");
        f("open circuit", "circuit ouvert");
        f("short to ground or open circuit", "court-circuit à la masse ou circuit ouvert");
        f("short to battery or open circuit", "court-circuit au plus batterie ou circuit ouvert");
        f("voltage too low", "tension trop basse");
        f("voltage too high", "tension trop élevée");
        f("current too low", "courant trop faible");
        f("current too high", "courant trop élevé");
        f("resistance too low", "résistance trop faible");
        f("resistance too high", "résistance trop élevée");
        f("voltage out of range", "tension hors plage");
        f("current out of range", "courant hors plage");
        f("resistance out of range", "résistance hors plage");
        f("intermittent circuit failure", "défaut intermittent du circuit");
        f("signal amplitude too small", "amplitude du signal trop faible");
        f("signal amplitude too large", "amplitude du signal trop élevée");
        f("signal stuck low", "signal bloqué à l'état bas");
        f("signal stuck high", "signal bloqué à l'état haut");
        f("signal waveform failure", "forme du signal incorrecte");
        f("signal changes too slowly", "le signal varie trop lentement");
        f("signal changes too fast", "le signal varie trop vite");
        f("signal bias out of range", "décalage du signal hors plage");
        f("signal invalid", "signal non valide");
        f("signal stuck in range", "signal figé dans la plage");
        f("signal erratic", "signal erratique");
        f("no signal", "pas de signal");
        f("frequency too low", "fréquence trop basse");
        f("frequency too high", "fréquence trop élevée");
        f("frequency incorrect", "fréquence incorrecte");
        f("checksum failure", "erreur de somme de contrôle");
        f("memory failure", "défaut de mémoire");
        f("special memory failure", "défaut de mémoire spéciale");
        f("data memory failure", "défaut de mémoire de données");
        f("program memory failure", "défaut de mémoire programme");
        f("calibration memory failure", "défaut de mémoire de calibration");
        f("watchdog/safety processor", "watchdog/processeur de sécurité");
        f("software supervision", "surveillance du logiciel");
        f("internal electronic failure", "défaut électronique interne");
        f("incorrect component installed", "composant monté incorrect");
        f("overtemperature", "surchauffe");
        f("not programmed", "non programmé");
        f("not activated", "non activé");
        f("deactivated", "désactivé");
        f("calibration missing", "calibration manquante");
        f("not configured", "non configuré");
        f("configuration invalid", "configuration non valide");
        f("software invalid/incompatible", "logiciel non valide/incompatible");
        f("signal calculation failure", "erreur de calcul du signal");
        f("signal comparison failure", "erreur de comparaison du signal");
        f("protection function timeout", "délai de la fonction de protection dépassé");
        f("signal implausible", "signal non plausible");
        f("too few signal transitions", "trop peu de transitions du signal");
        f("too many signal transitions", "trop de transitions du signal");
        f("signal incorrect after event", "signal incorrect après un événement");
        f("event information", "information sur un événement");
        f("actuator stuck", "actionneur bloqué");
        f("actuator stuck open", "actionneur bloqué ouvert");
        f("actuator stuck closed", "actionneur bloqué fermé");
        f("actuator slipping", "patinage de l'actionneur");
        f("emergency position not reachable", "position d'urgence inaccessible");
        f("wrong mounting position", "position de montage incorrecte");
        f("commanded position not reachable", "position demandée inaccessible");
        f("alignment incorrect", "alignement incorrect");
        f("mechanical linkage failure", "défaut de liaison mécanique");
        f("leak", "fuite");
        f("fluid level too low", "niveau de liquide trop bas");
        f("invalid data received", "données reçues non valides");
        f("message counter incorrect", "compteur de messages incorrect");
        f("message protection value incorrect", "valeur de protection du message incorrecte");
        f("signal below allowed range", "signal sous la plage autorisée");
        f("signal above allowed range", "signal au-dessus de la plage autorisée");
        f("message missing", "message manquant");
        f("bus off", "bus désactivé (bus off)");
        f("erratic bus failure", "défaut erratique du bus");
        f("parametric deviation", "écart de paramètre");
        f("performance or function incorrect", "performance ou fonctionnement incorrect");
        f("no operation", "aucun fonctionnement");
        f("unexpected operation", "fonctionnement inattendu");
        f("incorrectly assembled", "montage incorrect");
        f("internal component failure", "défaut interne du composant");
        f("operation obstructed", "fonctionnement entravé");
        f("component overtemperature", "surchauffe du composant");
        f("12 V system voltage too low", "Tension du réseau 12 V trop basse");
        f("12 V system voltage too high", "Tension du réseau 12 V trop élevée");
        f("Isolation fault in the high-voltage system", "Défaut d'isolement du système haute tension");
        f("Data bus A: module communication off", "Bus de données A : communication des calculateurs coupée");
        f("Lost communication with powertrain control module", "Perte de communication avec le calculateur de motorisation");
        f("Lost communication with drive motor control", "Perte de communication avec la commande du moteur électrique");
        f("Lost communication with battery control", "Perte de communication avec la gestion de la batterie");
        f("Lost communication with ABS", "Perte de communication avec l'ABS");
        f("Lost communication with steering", "Perte de communication avec la direction");
        f("Lost communication with body control module", "Perte de communication avec le calculateur de carrosserie");
        f("Lost communication with gateway A", "Perte de communication avec la passerelle A");
        f("Lost communication with airbag", "Perte de communication avec l'airbag");
        f("Lost communication with instrument cluster", "Perte de communication avec le combiné d'instruments");
        f("Lost communication with climate control", "Perte de communication avec la climatisation");
        f("Motor electronics coolant pump: control circuit", "Pompe de refroidissement de l'électronique de puissance : circuit de commande");
        f("DC/DC converter: status circuit", "Convertisseur DC/DC : circuit d'état");
        f("High-voltage interlock circuit", "Boucle de sécurité haute tension (interlock)");
        f("High-voltage interlock circuit: signal low", "Boucle de sécurité haute tension (interlock) : signal trop bas");
        f("High-voltage interlock circuit: signal high", "Boucle de sécurité haute tension (interlock) : signal trop haut");
        f("Drive motor control module", "Calculateur du moteur électrique");
        f("Battery control module", "Calculateur de gestion de la batterie");
        f("Drive motor overheated", "Surchauffe du moteur électrique");
        f("Drive motor inverter overheated", "Surchauffe de l'onduleur du moteur électrique");
        f("Drive motor position sensor: circuit", "Capteur de position du moteur électrique : circuit");
        f("Drive motor inverter: performance", "Onduleur du moteur électrique : fonctionnement incorrect");
        f("Motor electronics overheated", "Surchauffe de l'électronique de puissance");
        f("High-voltage battery: state of charge low", "Batterie haute tension : niveau de charge bas");
        f("High-voltage battery overheated", "Surchauffe de la batterie haute tension");
        f("High-voltage battery: deterioration", "Batterie haute tension : dégradation");
        f("High-voltage battery: replacement requested", "Batterie haute tension : remplacement demandé");
        f("Drive motor: performance", "Moteur électrique : fonctionnement incorrect");
        f("Inverter cooling system: performance", "Refroidissement de l'onduleur : fonctionnement incorrect");
        f("DC/DC converter: performance", "Convertisseur DC/DC : fonctionnement incorrect");
        f("High-voltage fuse", "Fusible haute tension");
        f("High-voltage battery temperature sensor A: circuit", "Capteur de température A de la batterie haute tension : circuit");
        f("High-voltage battery, positive contactor: circuit", "Batterie haute tension, contacteur positif : circuit");
        f("High-voltage battery, positive contactor: stuck closed", "Batterie haute tension, contacteur positif : bloqué fermé");
        f("High-voltage battery, positive contactor: stuck open", "Batterie haute tension, contacteur positif : bloqué ouvert");
        f("High-voltage battery, negative contactor: circuit", "Batterie haute tension, contacteur négatif : circuit");
        f("High-voltage battery, negative contactor: stuck closed", "Batterie haute tension, contacteur négatif : bloqué fermé");
        f("High-voltage battery, negative contactor: stuck open", "Batterie haute tension, contacteur négatif : bloqué ouvert");
        f("High-voltage isolation sensor: circuit", "Capteur d'isolement haute tension : circuit");
        f("High-voltage battery current sensor: circuit", "Capteur de courant de la batterie haute tension : circuit");
        f("High-voltage battery, precharge contactor: circuit", "Batterie haute tension, contacteur de précharge : circuit");
        f("High-voltage battery, precharge contactor: stuck closed", "Batterie haute tension, contacteur de précharge : bloqué fermé");
        f("High-voltage battery: voltage too low", "Batterie haute tension : tension trop basse");
        f("High-voltage battery: voltage too high", "Batterie haute tension : tension trop élevée");
        f("High-voltage battery: temperature too low", "Batterie haute tension : température trop basse");
        f("High-speed CAN bus", "Bus CAN haute vitesse");
        f("Lost communication with gear selector", "Perte de communication avec le sélecteur de marche");
        f("Lost communication with battery control B", "Perte de communication avec la gestion de la batterie B");
        f("Lost communication with vehicle dynamics control", "Perte de communication avec le contrôle dynamique du véhicule");
        f("Lost communication with steering angle sensor", "Perte de communication avec le capteur d'angle de volant");
        f("Lost communication with tyre pressure monitor", "Perte de communication avec la surveillance de pression des pneus");
        f("Lost communication with parking brake", "Perte de communication avec le frein de stationnement");
        f("Lost communication with brake system", "Perte de communication avec le système de freinage");
        f("Lost communication with parking assistance", "Perte de communication avec l'aide au stationnement");
        f("Lost communication with immobiliser", "Perte de communication avec l'antidémarrage");
        f("Lost communication with radio", "Perte de communication avec la radio");
        f("Lost communication with telematics", "Perte de communication avec la télématique");
        f("Lost communication with steering column module", "Perte de communication avec le module de colonne de direction");
        f("Lost communication with front distance sensor", "Perte de communication avec le capteur de distance avant");
        f("Lost communication with hybrid/electric powertrain control", "Perte de communication avec la gestion de la motorisation hybride/électrique");
        f("Lost communication with DC/DC converter", "Perte de communication avec le convertisseur DC/DC");
        f("Vehicle control (EVC/VCM)", "Gestion du véhicule (EVC/VCM)");
        f("High-voltage battery (LBC)", "Batterie haute tension (LBC)");
        f("High-voltage battery 2 (LBC2)", "Batterie haute tension 2 (LBC2)");
        f("DC/DC converter", "Convertisseur DC/DC");
        f("On-board charger (OBC)", "Chargeur embarqué (OBC)");
        f("Motor inverter (INV)", "Onduleur du moteur (INV)");
        f("Heat pump / A/C (HVAC 2)", "Pompe à chaleur / clim (HVAC 2)");
        f("Security gateway (S-GW4)", "Passerelle de sécurité (S-GW4)");
        f("Body control (BCM/UCH)", "Calculateur de carrosserie (BCM/UCH)");
        f("Instrument cluster", "Combiné d'instruments");
        f("Climate control panel", "Commande de climatisation");
        f("Power distribution (IPDM/USM)", "Distribution électrique (IPDM/USM)");
        f("Chassis control (IDM)", "Gestion du châssis (IDM)");
        f("Gear selector (SCU)", "Sélecteur de marche (SCU)");
        f("Key / hands-free", "Clé / mains libres");
        f("Multimedia interface (MIU)", "Interface multimédia (MIU)");
        f("Telematics (IVC/TCU)", "Télématique (IVC/TCU)");
        f("Charge port PLC", "Prise de charge CPL (PLC)");
        f("Pedestrian warning sound (VSP)", "Avertisseur sonore piétons (VSP)");
        f("Parking sensors", "Capteurs de stationnement");
        f("Brakes ABS/ESP", "Freins ABS/ESP");
        f("Brake booster (E-ACT)", "Servofrein (E-ACT)");
        f("Steering (EPS)", "Direction (EPS)");
        f("Airbag (SRS)", "Airbag (SRS)");
        f("Front radar", "Radar avant");
        f("Front camera", "Caméra avant");
        f("Driver assistance (ADAS)", "Aides à la conduite (ADAS)");
        f("Power seat adjustment", "Réglage électrique des sièges");
        f("Seat adjustment", "Réglage des sièges");
        f("Surround view camera", "Caméra 360°");
        f("Surround view camera (AVM)", "Caméra 360° (AVM)");
        f("Blind spot warning (left and right radar)", "Surveillance des angles morts (radars gauche et droit)");
        f("Blind spot radar left", "Radar d'angle mort gauche");
        f("Blind spot radar right", "Radar d'angle mort droit");
        f("Adapter does not respond to ", "L'adaptateur ne répond pas à ");
        f("The adapter restarted in between. Check the plug and reconnect.",
                "L'adaptateur a redémarré entre-temps. Vérifiez la prise et reconnectez-vous.");
        f("The adapter keeps sending data. It is faulty or not an OBD adapter.",
                "L'adaptateur envoie des données en continu. Il est défectueux ou n'est pas un adaptateur OBD.");
        f("Adapter rejects ", "L'adaptateur rejette ");
        f(": ", " : ");
        f("not measurable (adapter shows ", "non mesurable (l'adaptateur affiche ");
        f("adapter buffer full", "mémoire tampon de l'adaptateur pleine");
        f("transmission error", "erreur de transmission");
        f("The adapter cannot reach the CAN bus. Is the car in READY, and is the plug seated?",
                "L'adaptateur n'atteint pas le bus CAN. La voiture est-elle en READY et la prise bien enfoncée ?");
        f("corrupted frame", "trame corrompue");
        f("frame lost", "trame perdue");
        f("only ", "seulement ");
        f(" bytes received", " octets reçus");
        f("1 module", "1 calculateur");
        f(" modules", " calculateurs");
        f("No module read", "Aucun calculateur lu");
        f("1 fault in ", "1 défaut dans ");
        f(" faults in ", " défauts dans ");
        f(", 1 module without faults", ", 1 calculateur sans défaut");
        f(" modules without faults", " calculateurs sans défaut");
        f(" of ", " sur ");
        f("No faults in ", "Aucun défaut dans ");
        f(" without response", " sans réponse");
        f(" not readable", " illisible(s)");
        f(" not queried", " non interrogé(s)");
        f(" – fault report\n", " – rapport de défauts\n");
        f("A fixed list of modules is read. openR (multimedia) is not included, and there may be more modules.\n\n",
                "Une liste fixe de calculateurs est lue. openR (multimédia) n'en fait pas partie, et il peut en exister d'autres.\n\n");
        f("no faults", "aucun défaut");
        f("1 fault", "1 défaut");
        f(" faults", " défauts");
        f("\nNo response: ", "\nPas de réponse : ");
        f("Demo (simulated)", "Démo (simulée)");
        f("Connection to the adapter lost", "Connexion à l'adaptateur perdue");
        f("Connection to the adapter closed", "Connexion à l'adaptateur fermée");
        f("Disconnected", "Déconnecté");
        f("Bluetooth is not ready", "Le Bluetooth n'est pas prêt");
        f("Adapter not reachable. Is it plugged in, and is no other OBD app connected?",
                "Adaptateur injoignable. Est-il branché, et aucune autre app OBD n'est-elle connectée ?");
        f("Adapter reports no services", "L'adaptateur n'annonce aucun service");
        f("Unknown Bluetooth LE adapter", "Adaptateur Bluetooth LE inconnu");
        f("Pairing with the adapter failed", "Échec de l'association avec l'adaptateur");
        f("Sending to the adapter failed", "Échec de l'envoi à l'adaptateur");
        f("The adapter sends too much data", "L'adaptateur envoie trop de données");
        f("No adapter at ", "Aucun adaptateur à l'adresse ");
        f(". Is the phone on the adapter's Wi-Fi?", ". Le téléphone est-il sur le Wi-Fi de l'adaptateur ?");
        f("Wi-Fi ", "Wi-Fi ");
    }
}
