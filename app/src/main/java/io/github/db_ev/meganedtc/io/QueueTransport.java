package io.github.db_ev.meganedtc.io;

import static io.github.db_ev.meganedtc.core.Lang.t;

import java.io.IOException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import io.github.db_ev.meganedtc.core.Transport;

/** Shared receive queue; a lost connection is reported on the next read. */
abstract class QueueTransport implements Transport {
    /** Upper limit, so that a faulty or foreign adapter cannot fill the phone with data. */
    static final int MAX = 1 << 17;

    private final LinkedBlockingQueue<Byte> queue = new LinkedBlockingQueue<Byte>(MAX);
    private volatile String failure;

    void feed(byte[] b, int n) {
        for (int i = 0; i < n && failure == null; i++)
            if (!queue.offer(b[i])) fail(t("The adapter sends too much data"));
    }
    void fail(String why) { failure = why; }

    @Override public int read(long timeoutMs) throws IOException {
        try {
            long end = System.nanoTime() + timeoutMs * 1000000L;
            while (true) {
                Byte b = queue.poll();
                if (b != null) return b & 0xFF;
                if (failure != null) throw new IOException(failure);
                long left = (end - System.nanoTime()) / 1000000L;
                if (left <= 0) return -1;
                b = queue.poll(Math.min(left, 200), TimeUnit.MILLISECONDS);
                if (b != null) return b & 0xFF;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(t("Cancelled"));
        }
    }
}
