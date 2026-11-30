package ru.adaptionwheel.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
        boolean active) {


        public static void encode(TimeWarpStatePayload payload, FriendlyByteBuf buf) {
        buf.writeUUID(payload.owner());
                buf.writeFloat(payload.speed());
                buf.writeLong(payload.clock());
                buf.writeBoolean(payload.tick());
                buf.writeBlockPos(payload.centre());
                buf.writeFloat(payload.radius());
                buf.writeBoolean(payload.active());
    }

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



    /** Sent to everybody who can see the sphere, including its owner. */
    public static void sendTo(ServerLevel level, UUID owner, float speed, long clock, boolean tick,
                              BlockPos centre, float radius, boolean active) {
        if (level == null) {
            return;
        }
        AdaptionNetworking.sendToPlayersNear(level,
                new net.minecraft.world.phys.Vec3(centre.getX(), centre.getY(), centre.getZ()),
                Math.max(64.0, radius), new TimeWarpStatePayload(owner, speed, clock, tick, centre, radius, active));
    }

    public static void sendTo(ServerPlayer player, TimeWarpStatePayload payload) {
        if (player != null) {
            ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload);
        }
    }
}
