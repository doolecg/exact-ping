package dev.exactping;

/** The sizes, colours and texts of the graph. Recalculated only when the history has changed. */
public final class PingGraph {
    public static final int BACKGROUND = 0x80000000;
    public static final int SUMMARY_COLOR = 0xFFAAAAAA;
    public static final int BAR_WIDTH = 2;
    public static final int PADDING = 2;
    private static final int TEXT_HEIGHT = 9;
    private static final int BARS_HEIGHT = 24;
    public static final int WIDTH = PingHistory.CAPACITY * BAR_WIDTH + 2 * PADDING;
    public static final int HEIGHT = PADDING + TEXT_HEIGHT + 1 + BARS_HEIGHT + PADDING;

    /** The ping a full-height bar stands for at least, so a good connection does not look like a bad one. */
    private static final int MIN_SCALE = 100;

    private final PingHistory history;
    private final int[] samples = new int[PingHistory.CAPACITY];
    private final int[] barHeights = new int[PingHistory.CAPACITY];
    private final int[] barColors = new int[PingHistory.CAPACITY];
    private int count;
    private long shownVersion = -1;
    private String currentLabel = "";
    private int currentColor;
    private String summaryLabel = "";

    PingGraph(PingHistory history) {
        this.history = history;
    }

    /** Catches up with the history. Returns false when there is nothing to draw yet. */
    public boolean refresh(PingFormatter formatter) {
        long version = history.version();
        if (version != shownVersion) {
            shownVersion = version;
            count = history.copyInto(samples);
            recalculate(formatter);
        }
        return count > 0;
    }

    void invalidate() {
        shownVersion = -1;
    }

    private void recalculate(PingFormatter formatter) {
        if (count == 0) {
            return;
        }

        int highest = 0;
        long total = 0;
        for (int i = 0; i < count; i++) {
            highest = Math.max(highest, samples[i]);
            total += samples[i];
        }

        int scale = Math.max(MIN_SCALE, highest);
        for (int i = 0; i < count; i++) {
            barHeights[i] = Math.max(1, Math.round((float) samples[i] / scale * BARS_HEIGHT));
            barColors[i] = formatter.color(samples[i]);
        }

        int latest = samples[count - 1];
        currentLabel = formatter.label(latest);
        currentColor = formatter.color(latest);
        summaryLabel = "avg " + total / count + "  max " + highest;
    }

    public int barCount() {
        return count;
    }

    /** The newest bar is always at the right edge. */
    public int barX(int index) {
        return PADDING + (PingHistory.CAPACITY - count + index) * BAR_WIDTH;
    }

    public int barHeight(int index) {
        return barHeights[index];
    }

    public int barColor(int index) {
        return barColors[index];
    }

    public String currentLabel() {
        return currentLabel;
    }

    public int currentColor() {
        return currentColor;
    }

    public String summaryLabel() {
        return summaryLabel;
    }
}
