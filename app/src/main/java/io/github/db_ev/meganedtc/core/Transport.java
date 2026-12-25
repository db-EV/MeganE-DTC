package io.github.db_ev.meganedtc.core;

import java.io.IOException;

/** Byte connection to the OBD adapter (Bluetooth, BLE, Wi-Fi or simulation). */
public interface Transport {
    void open() throws IOException;
    void write(byte[] data) throws IOException;
    /** Next byte, or -1 if nothing arrived in time. */
    int read(long timeoutMs) throws IOException;
    void close();
    String name();
}
