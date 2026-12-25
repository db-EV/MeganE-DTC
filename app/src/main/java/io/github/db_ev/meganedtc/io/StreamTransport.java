package io.github.db_ev.meganedtc.io;

import static io.github.db_ev.meganedtc.core.Lang.t;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.UUID;

/** Adapter with a data stream: classic Bluetooth (SPP) or Wi-Fi (TCP). */
public abstract class StreamTransport extends QueueTransport {
    private InputStream in;
    private OutputStream out;
    private volatile boolean closed;

    void start(InputStream i, OutputStream o) {
        in = i; out = o;
        Thread t = new Thread("obd-read") {
            @Override public void run() {
                byte[] b = new byte[512];
                try {
                    int n;
                    while ((n = in.read(b)) >= 0) feed(b, n);
                    fail(t("Connection to the adapter closed"));
                } catch (IOException e) {
                    if (!closed) fail(t("Connection to the adapter lost"));
                }
            }
        };
        t.setDaemon(true);
        t.start();
    }

    @Override public void write(byte[] data) throws IOException { out.write(data); out.flush(); }

    @Override public void close() { closed = true; fail(t("Disconnected")); shut(); }

    abstract void shut();

    public static final class Classic extends StreamTransport {
        private static final UUID SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
        private final BluetoothDevice device;
        private final String name;
        private volatile BluetoothSocket socket;

        public Classic(BluetoothDevice d, String name) { device = d; this.name = name; }

        @Override public void open() throws IOException {
            socket = device.createRfcommSocketToServiceRecord(SPP);
            try { socket.connect(); }
            catch (IOException e) {
                shut();
                socket = device.createInsecureRfcommSocketToServiceRecord(SPP);
                try { socket.connect(); }
                catch (IOException e2) {
                    shut();
                    throw new IOException(t("Adapter not reachable. Is it plugged in, and is no other OBD app connected?"));
                }
            }
            start(socket.getInputStream(), socket.getOutputStream());
        }

        @Override void shut() { try { if (socket != null) socket.close(); } catch (IOException ignored) { } }
        @Override public String name() { return name; }
    }

    public static final class Wifi extends StreamTransport {
        private final Context context;
        private final String host;
        private final int port;
        private volatile Socket socket;

        public Wifi(Context c, String host, int port) { context = c; this.host = host; this.port = port; }

        @Override public void open() throws IOException {
            socket = new Socket();
            // The adapter's Wi-Fi has no internet; Android would otherwise use mobile data.
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            for (Network n : cm.getAllNetworks()) {
                NetworkCapabilities c = cm.getNetworkCapabilities(n);
                if (c != null && c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) { n.bindSocket(socket); break; }
            }
            try { socket.connect(new InetSocketAddress(host, port), 6000); }
            catch (IOException e) {
                shut();
                throw new IOException(t("No adapter at ") + host + ":" + port + t(". Is the phone on the adapter's Wi-Fi?"));
            }
            socket.setTcpNoDelay(true);
            start(socket.getInputStream(), socket.getOutputStream());
        }

        @Override void shut() { try { if (socket != null) socket.close(); } catch (IOException ignored) { } }
        @Override public String name() { return t("Wi-Fi ") + host; }
    }
}
