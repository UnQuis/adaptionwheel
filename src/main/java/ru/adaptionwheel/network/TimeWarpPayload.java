package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.TimeWarpAbility;

/** Client -> server: the player pressed the ability key while Time Warp is selected. */
public record TimeWarpPayload() implements CustomPacketPayload {

    public static final TimeWarpPayload INSTANCE = new TimeWarpPayload();

    public static final Type<TimeWarpPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "time_warp"));

    public static final StreamCodec<FriendlyByteBuf, TimeWarpPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send() {
        ClientPacketDistributor.sendToServer(INSTANCE);
    }

    public static void handle(TimeWarpPayload payload, ServerPlayer player) {
        TimeWarpAbility.start(player);
    }
}
