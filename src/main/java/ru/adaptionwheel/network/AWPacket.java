package ru.adaptionwheel.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/** 1.20.4 uses PacketDistributor targets; this keeps every call site unchanged. */
public final class AWPacket {

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.PLAYER.with(player).send(payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.SERVER.noArg().send(payload);
    }

    public static void sendToPlayersNear(Level level, ServerPlayer excluded, double x, double y, double z,
                                         double radius, CustomPacketPayload payload) {
        PacketDistributor.NEAR.with(new PacketDistributor.TargetPoint(
                excluded, x, y, z, radius, level.dimension())).send(payload);
    }

    private AWPacket() {
    }
}
