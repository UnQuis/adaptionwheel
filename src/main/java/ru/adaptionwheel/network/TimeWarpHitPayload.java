package ru.adaptionwheel.network;

import java.util.UUID;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import ru.adaptionwheel.AdaptionWheel;

/**
 * Server -&gt; client: a buffered hit finally landed when a Time Warp zone ended.
 *
 * <p>Damage itself is authoritative on the server; this packet only lets the client play the
 * impact sound where the hit happened. It is deliberately small and carries no damage to apply.
 */
public record TimeWarpHitPayload(UUID owner, int targetId, float x, float y, float z,
                                 boolean critical, int hits, float damage) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "time_warp_hit");

    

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

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(this.owner);
                        buf.writeVarInt(this.targetId);
                        buf.writeFloat(this.x);
                        buf.writeFloat(this.y);
                        buf.writeFloat(this.z);
                        buf.writeBoolean(this.critical);
                        buf.writeVarInt(this.hits);
                        buf.writeFloat(this.damage);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void apply(TimeWarpHitPayload payload) {
        ru.adaptionwheel.client.TimeWarpClient.playHit(payload);
    }
}
