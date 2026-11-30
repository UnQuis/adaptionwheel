package ru.adaptionwheel.network;
import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.menu.TradeMenu;

public record TradeActionPayload(Action action, int value) {

    public enum Action {

        SELECT,

        EXCHANGE
    }


        public static void encode(TradeActionPayload payload, FriendlyByteBuf buf) {
        buf.writeByte(payload.action.ordinal());
                        buf.writeVarInt(payload.value);
    }

    public static TradeActionPayload decode(FriendlyByteBuf buf) {
        Action[] actions = Action.values();
                        int ordinal = buf.readByte() & 0xFF;
                        Action action = ordinal < actions.length ? actions[ordinal] : Action.EXCHANGE;
                        return new TradeActionPayload(action, buf.readVarInt());
    }



    public static void select(int index) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new TradeActionPayload(Action.SELECT, index));
    }

    public static void exchange() {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new TradeActionPayload(Action.EXCHANGE, 0));
    }

    public static void handle(TradeActionPayload payload, ServerPlayer player) {
        if (!(player.containerMenu instanceof TradeMenu menu)) {
            return;
        }
        switch (payload.action()) {
            case SELECT -> menu.select(payload.value());
            case EXCHANGE -> menu.exchange();
        }
    }
}
