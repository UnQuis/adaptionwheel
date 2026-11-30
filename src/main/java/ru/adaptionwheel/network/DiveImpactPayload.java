package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.DimensionImpactFX;

/**
 * Server -&gt; client: play the manga impact panel when a Dive lands.
 *
 * <p>It travels separately from the crater because the server decides when the landing happened.
 * Nearby players get it too — a slam that only punched the diver's screen would look like a
 * private effect rather than something that happened in the world.
 */
public record DiveImpactPayload() {

    public static final DiveImpactPayload INSTANCE = new DiveImpactPayload();


        public static void encode(DiveImpactPayload payload, FriendlyByteBuf buf) {}

    public static DiveImpactPayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }



    public static void sendNear(ServerPlayer source) {
        if (!(source.level() instanceof ServerLevel level)) {
            return;
        }
        double radiusSq = 64.0 * 64.0;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(source) <= radiusSq) {
                ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), INSTANCE);
            }
        }
    }

    public static void apply(DiveImpactPayload payload) {
        DimensionImpactFX.trigger();
    }
}
