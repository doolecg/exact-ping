package dev.exactping;

import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ExactPing {
    public static final String MOD_ID = "exactping";
    public static final Logger LOGGER = LoggerFactory.getLogger("Exact Ping");

    private final Path configFile;
    private final PingHistory history = new PingHistory();
    private final PingGraph graph = new PingGraph(history);
    private volatile ExactPingConfig config;
    private volatile PingFormatter formatter;

    private ExactPing() {
        configFile = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("exactping.json");
        reloadConfig();
    }

    public static ExactPing get() {
        return Holder.INSTANCE;
    }

    public ExactPingConfig config() {
        return config;
    }

    public PingFormatter formatter() {
        return formatter;
    }

    public PingHistory history() {
        return history;
    }

    public PingGraph graph() {
        return graph;
    }

    public void reloadConfig() {
        ExactPingConfig loaded = ExactPingConfig.load(configFile);
        formatter = new PingFormatter(loaded);
        config = loaded;
        graph.invalidate();
    }

    private static final class Holder {
        private static final ExactPing INSTANCE = new ExactPing();
    }
}
