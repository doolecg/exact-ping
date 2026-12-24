package dev.exactping;

/** The last pings measured on this connection, one a second. Written on the network thread, read while drawing. */
public final class PingHistory {
    public static final int CAPACITY = 60;

    /** The vanilla F3 network chart also asks for pings, once a tick. Without a gap its answers would flood the graph. */
    private static final long MIN_GAP_NANOS = 500_000_000L;

    private final int[] samples = new int[CAPACITY];
    private int count;
    private int next;
    private long lastAddNanos;
    private boolean hasSample;
    private long version;

    PingHistory() {
    }

    public synchronized void add(int pingMillis) {
        long now = System.nanoTime();
        if (hasSample && now - lastAddNanos < MIN_GAP_NANOS) {
            return;
        }
        hasSample = true;
        lastAddNanos = now;
        samples[next] = Math.max(0, Math.min(pingMillis, PingFormatter.MAX_SHOWN));
        next = (next + 1) % CAPACITY;
        count = Math.min(count + 1, CAPACITY);
        version++;
    }

    public synchronized void clear() {
        count = 0;
        next = 0;
        hasSample = false;
        version++;
    }

    /** Changes with every change to the samples, so a reader can tell whether it is up to date. */
    public synchronized long version() {
        return version;
    }

    /** Copies the samples, oldest first, and returns how many there are. */
    public synchronized int copyInto(int[] target) {
        int start = (next - count + CAPACITY) % CAPACITY;
        for (int i = 0; i < count; i++) {
            target[i] = samples[(start + i) % CAPACITY];
        }
        return count;
    }
}
