package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

public record FistProgressPayload(int done, int total) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "fist_progress");

    public static final StreamCodec<FriendlyByteBuf, FistProgressPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.done);
                buf.writeVarInt(payload.total);
            },
            buf -> new FistProgressPayload(buf.readVarInt(), buf.readVarInt()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static FistProgressPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(ServerPlayer player, int done, int total) {
        AWNetwork.sendToPlayer(player, new FistProgressPayload(done, total));
    }

    public static void apply(FistProgressPayload payload) {
        ClientAdaption.fistProgressDone = payload.done();
        ClientAdaption.fistProgressTotal = payload.total();
    }
}
