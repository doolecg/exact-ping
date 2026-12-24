package dev.exactping.mixin;

import dev.exactping.ExactPing;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Unique
    private static final int TICKS_BETWEEN_REQUESTS = 20;

    @Unique
    private int exactping$ticksUntilRequest = TICKS_BETWEEN_REQUESTS;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void exactping$newConnection(CallbackInfo ci) {
        ExactPing.get().history().clear();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void exactping$requestPing(CallbackInfo ci) {
        if (ExactPing.get().config().graphActive() && --exactping$ticksUntilRequest <= 0) {
            exactping$ticksUntilRequest = TICKS_BETWEEN_REQUESTS;
            ((ClientPacketListener) (Object) this).send(new ServerboundPingRequestPacket(Util.getMillis()));
        }
    }

    @Inject(method = "handlePongResponse", at = @At("HEAD"))
    private void exactping$recordPing(ClientboundPongResponsePacket packet, CallbackInfo ci) {
        ExactPing mod = ExactPing.get();
        if (mod.config().graphActive()) {
            long elapsed = Util.getMillis() - packet.time();
            mod.history().add((int) Math.max(0, Math.min(elapsed, Integer.MAX_VALUE)));
        }
    }
}
