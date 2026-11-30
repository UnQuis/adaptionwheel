package ru.adaptionwheel.network;

import java.util.UUID;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.AdaptionWheel;

/**
 * Server -&gt; client: a buffered hit finally landed when a Time Warp zone ended.
 *
 * <p>Damage itself is authoritative on the server; this packet only lets the client play the
 * impact sound where the hit happened. It is deliberately small and carries no damage to apply.
 */
public record TimeWarpHitPayload(UUID owner, int targetId, float x, float y, float z,
                                 boolean critical, int hits, float damage) {


        public static void encode(TimeWarpHitPayload payload, FriendlyByteBuf buf) {
        buf.writeUUID(payload.owner);
                buf.writeVarInt(payload.targetId);
                buf.writeFloat(payload.x);
                buf.writeFloat(payload.y);
                buf.writeFloat(payload.z);
                buf.writeBoolean(payload.critical);
                buf.writeVarInt(payload.hits);
                buf.writeFloat(payload.damage);
    }

    public static TimeWarpHitPayload decode(FriendlyByteBuf buf) {
        return new TimeWarpHitPayload(
                    buf.readUUID(),
                    buf.readVarInt(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readFloat());
    }



    public static void apply(TimeWarpHitPayload payload) {
        ru.adaptionwheel.client.TimeWarpClient.playHit(payload);
    }
}
