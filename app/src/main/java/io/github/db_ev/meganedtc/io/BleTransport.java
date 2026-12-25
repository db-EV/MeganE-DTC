package io.github.db_ev.meganedtc.io;

import static io.github.db_ev.meganedtc.core.Lang.t;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Bluetooth LE adapter with "serial" characteristics (Vgate, OBDLink CX, Veepeak, clones). */
public final class BleTransport extends QueueTransport {
    private static final UUID CCCD = uuid("2902");
    /** Service, receive, send */
    private static final UUID[][] KNOWN = {
        {uuid("18f0"), uuid("2af0"), uuid("2af1")},
        {uuid("fff0"), uuid("fff1"), uuid("fff2")},
        {uuid("ffe0"), uuid("ffe1"), uuid("ffe1")},
        {UUID.fromString("e7810a71-73ae-499d-8c15-faa9aef0c3f2"),
         UUID.fromString("bef8d6c9-9c21-4c9e-b632-bd58c1009f9f"),
         UUID.fromString("bef8d6c9-9c21-4c9e-b632-bd58c1009f9f")},
    };

    private final Context context;
    private final BluetoothDevice device;
    private final String name;
    private final LinkedBlockingQueue<String> events = new LinkedBlockingQueue<String>();
    private volatile BluetoothGatt gatt;
    private BluetoothGattCharacteristic tx;
    private volatile boolean ready;

    public BleTransport(Context c, BluetoothDevice d, String name) { context = c; device = d; this.name = name; }

    private static UUID uuid(String s) { return UUID.fromString("0000" + s + "-0000-1000-8000-00805f9b34fb"); }

    private final BluetoothGattCallback callback = new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt g, int status, int state) {
            if (state == BluetoothProfile.STATE_CONNECTED) events.add("connected");
            else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                events.add("disconnected");
                if (ready) fail(t("Connection to the adapter lost"));
            }
        }
        @Override public void onServicesDiscovered(BluetoothGatt g, int status) {
            events.add(status == 0 ? "services" : "error");
        }
        @Override public void onDescriptorWrite(BluetoothGatt g, BluetoothGattDescriptor d, int status) {
            events.add(status == 0 ? "descriptor" : "denied");
        }
        @Override public void onCharacteristicWrite(BluetoothGatt g, BluetoothGattCharacteristic c, int status) {
            events.add(status == 0 ? "written" : "error");
        }
        @Override public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic c) {
            byte[] v = c.getValue();
            if (v != null) feed(v, v.length);
        }
    };

    private String await(long ms) throws IOException {
        try {
            String e = events.poll(ms, TimeUnit.MILLISECONDS);
            return e == null ? "timeout" : e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(t("Cancelled"));
        }
    }

    private void expect(String what, long ms, String message) throws IOException {
        if (!await(ms).equals(what)) { close(); throw new IOException(message); }
    }

    @Override public void open() throws IOException {
        gatt = device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE);
        if (gatt == null) throw new IOException(t("Bluetooth is not ready"));
        expect("connected", 15000, t("Adapter not reachable. Is it plugged in, and is no other OBD app connected?"));
        gatt.discoverServices();
        expect("services", 15000, t("Adapter reports no services"));

        BluetoothGattCharacteristic rx = null;
        for (UUID[] k : KNOWN) {
            BluetoothGattService s = gatt.getService(k[0]);
            if (s == null) continue;
            rx = s.getCharacteristic(k[1]);
            tx = s.getCharacteristic(k[2]);
            if (rx != null && tx != null) break;
        }
        if (rx == null || tx == null) { close(); throw new IOException(t("Unknown Bluetooth LE adapter")); }

        gatt.setCharacteristicNotification(rx, true);
        BluetoothGattDescriptor d = rx.getDescriptor(CCCD);
        if (d != null) {
            d.setValue((rx.getProperties() & BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0
                    ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    : BluetoothGattDescriptor.ENABLE_INDICATION_VALUE);
            gatt.writeDescriptor(d);
            String e = await(40000);                       // time for the pairing dialog
            for (int i = 0; e.equals("denied") && i < 20; i++) {
                try { Thread.sleep(1500); } catch (InterruptedException x) { throw new IOException(t("Cancelled")); }
                if (device.getBondState() == BluetoothDevice.BOND_BONDING) continue;
                gatt.writeDescriptor(d);
                e = await(10000);
            }
            if (!e.equals("descriptor")) { close(); throw new IOException(t("Pairing with the adapter failed")); }
        }
        ready = true;
    }

    @Override public void write(byte[] data) throws IOException {
        boolean ack = (tx.getProperties() & BluetoothGattCharacteristic.PROPERTY_WRITE) != 0;
        tx.setWriteType(ack ? BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                            : BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
        for (int i = 0; i < data.length; i += 20) {
            events.clear();
            tx.setValue(Arrays.copyOfRange(data, i, Math.min(i + 20, data.length)));
            BluetoothGatt g = gatt;
            if (g == null || !g.writeCharacteristic(tx)) throw new IOException(t("Sending to the adapter failed"));
            if (!await(5000).equals("written")) throw new IOException(t("Connection to the adapter lost"));
        }
    }

    @Override public void close() {
        ready = false;
        fail(t("Disconnected"));
        BluetoothGatt g = gatt;
        gatt = null;
        if (g != null) { g.disconnect(); g.close(); }
    }

    @Override public String name() { return name; }
}
