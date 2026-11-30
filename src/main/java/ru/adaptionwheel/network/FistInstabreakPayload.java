package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.FistMastery;

public record FistInstabreakPayload(boolean active) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "fist_instabreak");

    public static final StreamCodec<FriendlyByteBuf, FistInstabreakPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBoolean(payload.active),
            buf -> new FistInstabreakPayload(buf.readBoolean()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static FistInstabreakPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(boolean active) {
        AWNetwork.sendToServer(new FistInstabreakPayload(active));
    }

    public static void handle(FistInstabreakPayload payload, ServerPlayer player) {

        FistMastery.setInstabreak(player, payload.active());
    }
}
