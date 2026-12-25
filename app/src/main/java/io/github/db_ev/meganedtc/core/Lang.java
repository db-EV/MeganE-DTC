package io.github.db_ev.meganedtc.core;

import java.util.HashMap;
import java.util.Map;

/**
 * English and German. The English text is the key: t("Disconnect") returns "Disconnect" or its translation.
 * To add a language, add a table like DE. A text without a translation stays English.
 */
public final class Lang {
    private Lang() {}

    public static volatile boolean english = true;

    private static final Map<String, String> DE = new HashMap<String, String>();

    public static String t(String en) {
        if (english) return en;
        String de = DE.get(en);
        return de != null ? de : en;
    }

    /** Name of the language the user can switch to, written in that language. */
    public static String other() { return english ? "Deutsch" : "English"; }

    static boolean has(String en) { return DE.containsKey(en); }

    private static void e(String en, String de) { DE.put(en, de); }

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
}
