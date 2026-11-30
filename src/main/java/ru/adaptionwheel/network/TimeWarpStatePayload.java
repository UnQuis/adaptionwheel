package ru.adaptionwheel.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;

import java.util.UUID;

/**
 * Server -&gt; client: one tick of a Time Warp zone.
 *
 * <p>The client runs the same clock decimator as the server, so the packet carries the logical
 * clock and the current slow-tick verdict rather than asking the client to guess from speed alone.
 */
public record TimeWarpStatePayload(
        UUID owner,
        float speed,
        long clock,
        boolean tick,
        BlockPos centre,
        float radius,
        boolean active) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "time_warp_state");

    

    public static TimeWarpStatePayload decode(FriendlyByteBuf buf) {
        return new TimeWarpStatePayload(
                            buf.readUUID(),
                            buf.readFloat(),
                            buf.readLong(),
                            buf.readBoolean(),
                            buf.readBlockPos(),
                            buf.readFloat(),
                            buf.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(this.owner());
                        buf.writeFloat(this.speed());
                        buf.writeLong(this.clock());
                        buf.writeBoolean(this.tick());
                        buf.writeBlockPos(this.centre());
                        buf.writeFloat(this.radius());
                        buf.writeBoolean(this.active());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    /** Sent to everybody who can see the sphere, including its owner. */
    public static void sendTo(ServerLevel level, UUID owner, float speed, long clock, boolean tick,
                              BlockPos centre, float radius, boolean active) {
        if (level == null) {
            return;
        }
        AWPacket.sendToPlayersNear(level, null, centre.getX(), centre.getY(), centre.getZ(),
                Math.max(64.0, radius), new TimeWarpStatePayload(owner, speed, clock, tick, centre, radius, active));
    }

    public static void sendTo(ServerPlayer player, TimeWarpStatePayload payload) {
        if (player != null) {
            AWPacket.sendToPlayer(player, payload);
        }
    }
}
