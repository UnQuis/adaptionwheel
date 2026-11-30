package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * Server -&gt; client: a mob was cut by a cursed slash, with the geometry of the cut plane.
 *
 * <p>The cut is server-authoritative: the target is removed there, and every client rebuilds the
 * two halves locally from this packet. Nothing about the halves is persisted or sent back.
 */
public record SlashCutPayload(int entityId, Vec3 point, Vec3 normal, Vec3 sweep, int ownerId)
        {


        public static void encode(SlashCutPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.entityId);
                buf.writeDouble(payload.point.x).writeDouble(payload.point.y).writeDouble(payload.point.z);
                buf.writeDouble(payload.normal.x).writeDouble(payload.normal.y).writeDouble(payload.normal.z);
                buf.writeDouble(payload.sweep.x).writeDouble(payload.sweep.y).writeDouble(payload.sweep.z);
                buf.writeVarInt(payload.ownerId);
    }

    public static SlashCutPayload decode(FriendlyByteBuf buf) {
        return new SlashCutPayload(buf.readVarInt(), new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                    buf.readVarInt());
    }



    public static void sendNear(ServerLevel level, Vec3 at, SlashCutPayload payload) {
        double radius = Math.max(0.0, AdaptionConfig.SLASH_CUT_NOTIFY_RADIUS.get());
        double radiusSq = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(at) <= radiusSq) {
                ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload);
            }
        }
    }

}
