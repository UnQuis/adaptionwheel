package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;

public record FireSlashPayload() {

    public static final FireSlashPayload INSTANCE = new FireSlashPayload();


        public static void encode(FireSlashPayload payload, FriendlyByteBuf buf) {}

    public static FireSlashPayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }



    public static void send() {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(INSTANCE);
    }

    public static void handle(FireSlashPayload payload, ServerPlayer player) {
        ru.adaptionwheel.server.SwordOfExterminationHandler.tryFireSlashes(player);
    }
}
