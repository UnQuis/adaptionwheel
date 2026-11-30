package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.menu.TradeMenu;

public record TradeActionPayload(Action action, int value) implements CustomPacketPayload {

    public enum Action {

        SELECT,

        EXCHANGE
    }

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "trade_action");

    

    public static TradeActionPayload decode(FriendlyByteBuf buf) {
        Action[] actions = Action.values();
                                int ordinal = buf.readByte() & 0xFF;
                                Action action = ordinal < actions.length ? actions[ordinal] : Action.EXCHANGE;
                                return new TradeActionPayload(action, buf.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeByte(this.action.ordinal());
                                buf.writeVarInt(this.value);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void select(int index) {
        AWPacket.sendToServer(new TradeActionPayload(Action.SELECT, index));
    }

    public static void exchange() {
        AWPacket.sendToServer(new TradeActionPayload(Action.EXCHANGE, 0));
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
