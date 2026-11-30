package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.DimensionImpactFX;

/**
 * Server -&gt; client: play the manga impact panel when a Dive lands.
 *
 * <p>It travels separately from the crater because the server decides when the landing happened.
 * Nearby players get it too — a slam that only punched the diver's screen would look like a
 * private effect rather than something that happened in the world.
 */
public record DiveImpactPayload() implements CustomPacketPayload {

    public static final DiveImpactPayload INSTANCE = new DiveImpactPayload();

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "dive_impact");

    public static final StreamCodec<FriendlyByteBuf, DiveImpactPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static DiveImpactPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void sendNear(ServerPlayer source) {
        if (!(source.level() instanceof ServerLevel level)) {
            return;
        }
        double radiusSq = 64.0 * 64.0;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(source) <= radiusSq) {
                AWNetwork.sendToPlayer(player, INSTANCE);
            }
        }
    }

    public static void apply(DiveImpactPayload payload) {
        DimensionImpactFX.trigger();
    }
}
