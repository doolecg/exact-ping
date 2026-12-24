package dev.exactping;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** The settings in {@code config/exactping.json}. A value that cannot be used is replaced by its default. */
public final class ExactPingConfig {
    private static final String DEFAULT_FORMAT = "%dms";
    private static final int DEFAULT_PLAIN_COLOR = 0xFFFFFFFF;

    private static final long MAX_FILE_BYTES = 16 * 1024;
    private static final int MAX_LABEL_LENGTH = 24;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final boolean enabled;
    private final String format;
    private final boolean colored;
    private final int plainColor;
    private final boolean shadow;
    private final boolean graph;

    private ExactPingConfig(FileLayout file) {
        enabled = file.enabled;
        format = checkedFormat(file.format);
        colored = file.colored;
        plainColor = parseColor(file.plainColor);
        shadow = file.shadow;
        graph = file.graph;
    }

    public boolean enabled() {
        return enabled;
    }

    public String format() {
        return format;
    }

    public boolean colored() {
        return colored;
    }

    public int plainColor() {
        return plainColor;
    }

    public boolean shadow() {
        return shadow;
    }

    public boolean graphActive() {
        return enabled && graph;
    }

    static ExactPingConfig load(Path file) {
        FileLayout layout = null;
        if (Files.isRegularFile(file)) {
            layout = read(file);
        } else {
            writeDefaults(file);
        }
        return new ExactPingConfig(layout != null ? layout : new FileLayout());
    }

    private static FileLayout read(Path file) {
        try {
            if (Files.size(file) > MAX_FILE_BYTES) {
                ExactPing.LOGGER.warn("{} is too large to be a settings file, using defaults", file.getFileName());
                return null;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                return GSON.fromJson(reader, FileLayout.class);
            }
        } catch (IOException | RuntimeException e) {
            ExactPing.LOGGER.warn("Could not read {}, using defaults: {}", file.getFileName(), e.toString());
            return null;
        }
    }

    private static void writeDefaults(Path file) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(new FileLayout(), writer);
            }
        } catch (IOException | RuntimeException e) {
            ExactPing.LOGGER.warn("Could not create {}: {}", file.getFileName(), e.toString());
        }
    }

    private static String checkedFormat(String format) {
        if (format == null) {
            return DEFAULT_FORMAT;
        }
        try {
            String longest = String.format(Locale.ROOT, format, PingFormatter.MAX_SHOWN);
            if (!longest.isEmpty()
                    && longest.length() <= MAX_LABEL_LENGTH
                    && longest.indexOf('\n') < 0
                    && longest.indexOf('\r') < 0) {
                return format;
            }
        } catch (RuntimeException e) {
            // Not a usable format string: handled below, the same as one that is too long.
        }
        ExactPing.LOGGER.warn("Ignoring \"format\" in the config, it has to be something like \"{}\"", DEFAULT_FORMAT);
        return DEFAULT_FORMAT;
    }

    private static int parseColor(String text) {
        if (text != null) {
            String hex = text.startsWith("#") ? text.substring(1) : text;
            if (hex.length() == 6) {
                try {
                    return 0xFF000000 | Integer.parseInt(hex, 16);
                } catch (NumberFormatException e) {
                    // Not hex digits: handled below, the same as the wrong length.
                }
            }
        }
        ExactPing.LOGGER.warn("Ignoring \"plainColor\" in the config, it has to be six hex digits like \"FFFFFF\"");
        return DEFAULT_PLAIN_COLOR;
    }

    /** The file as Gson reads and writes it. The field names are the option names. */
    private static final class FileLayout {
        boolean enabled = true;
        String format = DEFAULT_FORMAT;
        boolean colored = true;
        String plainColor = "FFFFFF";
        boolean shadow = true;
        boolean graph = true;
    }
}
