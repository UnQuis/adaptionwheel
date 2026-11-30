package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

public record FistProgressPayload(int done, int total) {


        public static void encode(FistProgressPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.done);
                buf.writeVarInt(payload.total);
    }

    public static FistProgressPayload decode(FriendlyByteBuf buf) {
        return new FistProgressPayload(buf.readVarInt(), buf.readVarInt());
    }



    public static void send(ServerPlayer player, int done, int total) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new FistProgressPayload(done, total));
    }

    public static void apply(FistProgressPayload payload) {
        ClientAdaption.fistProgressDone = payload.done();
        ClientAdaption.fistProgressTotal = payload.total();
    }
}
