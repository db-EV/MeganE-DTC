# MeganE DTC

Android app that reads and clears the fault codes (DTCs) of the fully electric **Renault Megane E-Tech Electric** through an
ELM327-compatible OBD adapter. DTC stands for diagnostic trouble code. The app speaks German, English
and French.

Free, no ads, no tracking, no third-party libraries. Android 7 or later.

> **Private, unofficial project with no connection to Renault. Use it at your own risk.**

## Before you start

- **Check home-made cables with a multimeter before plugging them in.** Swapped contacts can put 12 V on the CAN bus and
  destroy modules. No app can protect you from that.
- Clearing does not fix the cause and cannot be undone. The workshop loses clues.
- With brake, steering, airbag or high-voltage faults, take the car to a workshop.
- Only use the app while the car is stationary, in P and showing READY, and not while charging.
- Unplug the adapter afterwards. It drains the 12 V battery, and many adapters accept anyone who knows the PIN 1234.

## What you need

- An ELM327 adapter with Bluetooth, Bluetooth LE or Wi-Fi. Cheap clones often fail on long responses.
  Tested with a Konnwei KW902 (Bluetooth).
- Access to the CAN bus. At the regular OBD port the security gateway often blocks access. The app was tested at the plug of
  the wireless phone charger, as described in this
  [forum thread (German)](https://www.megane-e-forum.de/forum/thread/1660-wireless-charger-nach-obd-adapter/).
  The app does not bypass the gateway. If the gateway refuses a request, the app says so.

## How to use it

1. Download the APK from the releases page and install it. The app is registered with Google's Android developer verification.
   Android may still ask you once to allow installing apps from your browser or file manager.
2. Try "Demo without a car" to get to know the app.
3. Pair the adapter in the Android settings (PIN usually 1234 or 0000), then connect it in the app.
4. Read all modules. Do not clear anything the first time.
5. If something goes wrong, use "Share log" and open an issue. Add the model year, the adapter and the plug you used.

The language follows the phone: German or French, otherwise English. The button at the bottom switches it.

## Features

- Reads 27 modules, plus seat adjustment, surround view camera and blind spot radar if you tick them under "Choose equipment"
- Shows code, failure type and state (active, pending, stored)
- Clears faults per module and saves a report first
- Saves and shares reports, searches the web for a code

## Status

| | |
| --- | --- |
| Tested on one Megane E-Tech built in 2022 with a Konnwei KW902 Bluetooth adapter | reading all 27 modules, clearing the instrument cluster |
| Tested against a simulated adapter only | everything else, including lost data and adapter restarts |
| Not tested | other model years and adapters, Bluetooth LE, Wi-Fi, the optional equipment |

Known limits: openR (multimedia) is not included. Most codes have no plain-text description, because Renault's texts are not
freely available. There may be modules the app does not know.

This app was developed with the help of AI. Reviews are welcome.

## What the app sends to the car

| Request | Purpose |
| --- | --- |
| `19 02 AF` (fallback `19 02 FF`) | read faults |
| `14 FF FF FF` | clear faults, only after confirmation |
| `10 03` / `10 01` | diagnostic session, only if a module refuses without one |

Nothing else is possible: `Elm.ALLOWED` rejects every other request, and addresses only exist in `Ecu.all()` and `Ecu.Option`.
The app never codes, programs or resets anything.

## Checks before clearing

1. You confirm that the car is stationary, in P and showing READY.
2. The adapter reports at least 11.8 V. This check is skipped if the adapter reports implausible values.
3. A cross-check shows that the adapter respects the target address and does not broadcast.
4. The module is selected and read again. Only if this very module responds does `Elm` release the clear command.
5. If a fault shows up that you have not seen yet, nothing is cleared.
6. Brakes, steering, airbag, chassis, gear selector, driver assistance and gateway: one at a time, and only if no fault is active.
7. If the adapter restarts unnoticed, the app stops.

## Privacy

The app only goes online when you tap the web search. Reports stay in the app's private storage (the latest 50) until you
share or delete them. Reports and logs do not contain the VIN.

## Checking the download

Released APKs are signed with this certificate (SHA-256). `apksigner verify --print-certs MeganeDTC.apk` shows it, without colons.

```
9A:AB:9D:B8:70:A3:42:F1:DB:EE:DB:AA:31:38:A8:D7:E9:10:97:99:C0:CE:38:58:7D:DC:3B:F4:70:69:B0:BF
```

## Building

Open the folder in Android Studio and run it, or use `./gradlew assembleDebug testDebugUnitTest`.
Your own build has a different signature than the released APK, so uninstall one before installing the other.
If you pass on a modified version, please use your own application ID. `io.github.db_ev.meganedtc` is registered to the key above.

- `core/`: logic without Android (`Elm` adapter, `IsoTp` frames, `Diag` UDS, `Dtc` codes, `Ecu` addresses, `SimTransport` demo)
- `io/`: Bluetooth Classic, Bluetooth LE, Wi-Fi
- `MainActivity`: user interface
- `Lang`: translations. The English text is the key, so a new language is one more table
  plus its code and name.

A new module is one line in `Ecu.all()`, a description for a code is one line in `Dtc.KNOWN`.

## Credits

- Module addresses: [ddt4all](https://github.com/cedricp/ddt4all) (GPL-3.0-or-later), project XCB, Megane E-Tech
- Protocol and behaviour of the CMF-EV platform: [Open Ariya](https://github.com/natwilson/open-ariya) (CC BY-SA 4.0)

Renault and Megane are trademarks of Renault. They are only used here to say which car the app is for.

## License

Copyright (C) 2026 db-EV

GPL-3.0-or-later, see [LICENSE](LICENSE). You may inspect, change and share the app. Versions you pass on must use the same
license and make their source code available. There is no warranty.
