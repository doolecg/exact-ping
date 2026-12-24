package dev.exactping;

import java.util.Locale;

/** Turns a ping into the text and colour shown on screen. */
public final class PingFormatter {
    public static final int MAX_SHOWN = 99999;

    private static final String UNKNOWN_LABEL = "?";
    private static final int UNKNOWN_COLOR = 0xFFAAAAAA;

    private static final int GREEN = 0xFF55FF55;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int RED = 0xFFFF5555;

    private static final int GOOD_PING = 50;
    private static final int OK_PING = 150;
    private static final int BAD_PING = 300;

    /** One entry per ping below 1000, so the list does not format a new string for every player every frame. */
    private final String[] labelCache = new String[1000];
    private final String format;
    private final boolean colored;
    private final int plainColor;

    PingFormatter(ExactPingConfig config) {
        format = config.format();
        colored = config.colored();
        plainColor = config.plainColor();
    }

    public String label(int ping) {
        if (ping < 0) {
            return UNKNOWN_LABEL;
        }
        if (ping >= labelCache.length) {
            return format(Math.min(ping, MAX_SHOWN));
        }

        String label = labelCache[ping];
        if (label == null) {
            label = format(ping);
            labelCache[ping] = label;
        }
        return label;
    }

    public int color(int ping) {
        if (!colored) {
            return plainColor;
        }
        if (ping < 0) {
            return UNKNOWN_COLOR;
        }
        if (ping <= GOOD_PING) {
            return GREEN;
        }
        if (ping < OK_PING) {
            return blend(GREEN, YELLOW, ping - GOOD_PING, OK_PING - GOOD_PING);
        }
        if (ping < BAD_PING) {
            return blend(YELLOW, RED, ping - OK_PING, BAD_PING - OK_PING);
        }
        return RED;
    }

    private String format(int ping) {
        return String.format(Locale.ROOT, format, ping);
    }

    private static int blend(int from, int to, int step, int steps) {
        int red = channel(from, to, 16, step, steps);
        int green = channel(from, to, 8, step, steps);
        int blue = channel(from, to, 0, step, steps);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static int channel(int from, int to, int shift, int step, int steps) {
        int start = from >> shift & 0xFF;
        int end = to >> shift & 0xFF;
        return start + Math.round((float) ((end - start) * step) / steps);
    }
}
