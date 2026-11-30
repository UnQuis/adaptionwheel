package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.PlayNetworkDirection;
import net.neoforged.neoforge.network.NetworkRegistry;
import net.neoforged.neoforge.network.simple.SimpleChannel;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.compat.StreamCodec;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Networking bridge for NeoForge 20.2's SimpleChannel (the 1.21 PayloadRegistrar API is absent). */
public final class AWNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(AdaptionWheel.MODID, "main"))
            .networkProtocolVersion(() -> "1")
            .clientAcceptedVersions(s -> true)
            .serverAcceptedVersions(s -> true)
            .simpleChannel();

    private static int nextId = 0;

    public static <T extends CustomPacketPayload> void registerClient(
            Class<T> type, StreamCodec<FriendlyByteBuf, T> codec, Consumer<T> handler) {
        CHANNEL.messageBuilder(type, nextId++, PlayNetworkDirection.PLAY_TO_CLIENT)
                .encoder((msg, buf) -> codec.encode(buf, msg))
                .decoder(codec::decode)
                .consumerMainThread((msg, ctx) -> handler.accept(msg))
                .add();
    }

    public static <T extends CustomPacketPayload> void registerServer(
            Class<T> type, StreamCodec<FriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.messageBuilder(type, nextId++, PlayNetworkDirection.PLAY_TO_SERVER)
                .encoder((msg, buf) -> codec.encode(buf, msg))
                .decoder(codec::decode)
                .consumerMainThread((msg, ctx) -> handler.accept(msg, ctx.getSender()))
                .add();
    }

    public static void registerAll() {
        if (nextId != 0) return;
        AdaptionNetworking.register();
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendToServer(CustomPacketPayload msg) {
        CHANNEL.sendToServer(msg);
    }

    public static void sendToAll(CustomPacketPayload msg) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static void sendToPlayersNear(net.minecraft.server.level.ServerLevel level,
                                          ServerPlayer excluded, double x, double y, double z,
                                          double radius, CustomPacketPayload msg) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                excluded, x, y, z, radius * radius, level.dimension())), msg);
    }

    private AWNetwork() { }
}
