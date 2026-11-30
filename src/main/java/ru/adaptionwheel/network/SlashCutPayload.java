package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * Server -&gt; client: a mob was cut by a cursed slash, with the geometry of the cut plane.
 *
 * <p>The cut is server-authoritative: the target is removed there, and every client rebuilds the
 * two halves locally from this packet. Nothing about the halves is persisted or sent back.
 */
public record SlashCutPayload(int entityId, Vec3 point, Vec3 normal, Vec3 sweep, int ownerId)
        implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "slash_cut");

    public static final StreamCodec<FriendlyByteBuf, SlashCutPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.entityId);
                buf.writeVec3(payload.point);
                buf.writeVec3(payload.normal);
                buf.writeVec3(payload.sweep);
                buf.writeVarInt(payload.ownerId);
            },
            buf -> new SlashCutPayload(buf.readVarInt(), buf.readVec3(), buf.readVec3(), buf.readVec3(),
                    buf.readVarInt()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static SlashCutPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void sendNear(ServerLevel level, Vec3 at, SlashCutPayload payload) {
        double radius = Math.max(0.0, AdaptionConfig.SLASH_CUT_NOTIFY_RADIUS.get());
        double radiusSq = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(at) <= radiusSq) {
                AWNetwork.sendToPlayer(player, payload);
            }
        }
    }

}
