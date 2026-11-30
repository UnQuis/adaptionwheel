package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.ModDataComponents;
import ru.adaptionwheel.data.WheelSkins;
import ru.adaptionwheel.server.AdaptionEvents;

public record SetSkinPayload(String skin) {


        public static void encode(SetSkinPayload payload, FriendlyByteBuf buf) {
        buf.writeUtf(payload.skin);
    }

    public static SetSkinPayload decode(FriendlyByteBuf buf) {
        return new SetSkinPayload(buf.readUtf());
    }



    public static void send(String skin) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new SetSkinPayload(skin));
    }

    public static void handle(SetSkinPayload payload, ServerPlayer player) {
        if (!WheelSkins.isValid(payload.skin())) {
            return;
        }
        AdaptionEvents.getWheelStack(player)
                .ifPresent(stack -> ru.adaptionwheel.data.ModDataComponents.setWheelSkin(stack, payload.skin()));
    }
}
