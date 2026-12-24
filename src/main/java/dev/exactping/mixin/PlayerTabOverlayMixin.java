package dev.exactping.mixin;

import dev.exactping.ExactPing;
import dev.exactping.PingFormatter;
import dev.exactping.PingGraph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    /** The width vanilla keeps free for the bars at the end of each row. */
    @Unique
    private static final int VANILLA_PING_SPACE = 13;
    @Unique
    private static final int ROW_HEIGHT = 9;
    @Unique
    private static final int NUMBER_MARGIN = 3;
    @Unique
    private static final int GAP_ABOVE_GRAPH = 3;

    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private @Nullable Component footer;

    @Unique
    private int exactping$rowsBottom = -1;

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void exactping$startFrame(CallbackInfo ci) {
        exactping$rowsBottom = -1;
    }

    @ModifyConstant(method = "extractContents", constant = @Constant(intValue = VANILLA_PING_SPACE))
    private int exactping$widenRow(int vanillaSpace) {
        ExactPing mod = ExactPing.get();
        ClientPacketListener connection = minecraft.getConnection();
        if (!mod.config().enabled() || connection == null) {
            return vanillaSpace;
        }

        PingFormatter formatter = mod.formatter();
        Font font = minecraft.font;
        int widest = 0;
        for (PlayerInfo info : connection.getListedOnlinePlayers()) {
            widest = Math.max(widest, font.width(formatter.label(info.getLatency())));
        }
        return Math.max(vanillaSpace, widest + NUMBER_MARGIN);
    }

    @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true)
    private void exactping$drawNumber(GuiGraphicsExtractor graphics, int slotWidth, int x, int y, PlayerInfo info, CallbackInfo ci) {
        exactping$rowsBottom = Math.max(exactping$rowsBottom, y + ROW_HEIGHT);

        ExactPing mod = ExactPing.get();
        if (!mod.config().enabled()) {
            return;
        }

        PingFormatter formatter = mod.formatter();
        Font font = minecraft.font;
        int ping = info.getLatency();
        String label = formatter.label(ping);
        int labelX = x + slotWidth - font.width(label) - 1;
        graphics.text(font, label, labelX, y, formatter.color(ping), mod.config().shadow());
        ci.cancel();
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void exactping$drawGraph(
            GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, @Nullable Objective displayObjective, CallbackInfo ci) {
        ExactPing mod = ExactPing.get();
        if (!mod.config().graphActive() || exactping$rowsBottom < 0) {
            return;
        }
        PingGraph graph = mod.graph();
        if (!graph.refresh(mod.formatter())) {
            return;
        }

        Font font = minecraft.font;
        int top = exactping$rowsBottom + GAP_ABOVE_GRAPH;
        if (footer != null) {
            // Wrapped at the same width as vanilla wraps it, to know how far down it reaches.
            top += font.split(footer, screenWidth - 50).size() * ROW_HEIGHT + 1;
        }

        int left = screenWidth / 2 - PingGraph.WIDTH / 2;
        int right = left + PingGraph.WIDTH;
        int bottom = top + PingGraph.HEIGHT;
        graphics.fill(left, top, right, bottom, PingGraph.BACKGROUND);

        int textY = top + PingGraph.PADDING;
        String summary = graph.summaryLabel();
        graphics.text(font, graph.currentLabel(), left + PingGraph.PADDING, textY, graph.currentColor(), true);
        graphics.text(font, summary, right - PingGraph.PADDING - font.width(summary), textY, PingGraph.SUMMARY_COLOR, true);

        int barsBottom = bottom - PingGraph.PADDING;
        for (int i = 0; i < graph.barCount(); i++) {
            int barLeft = left + graph.barX(i);
            graphics.fill(barLeft, barsBottom - graph.barHeight(i), barLeft + PingGraph.BAR_WIDTH, barsBottom, graph.barColor(i));
        }
    }
}
