package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.FistMastery;

public record FistInstabreakPayload(boolean active) {


        public static void encode(FistInstabreakPayload payload, FriendlyByteBuf buf) {
        buf.writeBoolean(payload.active);
    }

    public static FistInstabreakPayload decode(FriendlyByteBuf buf) {
        return new FistInstabreakPayload(buf.readBoolean());
    }



    public static void send(boolean active) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new FistInstabreakPayload(active));
    }

    public static void handle(FistInstabreakPayload payload, ServerPlayer player) {

        FistMastery.setInstabreak(player, payload.active());
    }
}
