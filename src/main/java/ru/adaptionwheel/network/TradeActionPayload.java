package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.menu.TradeMenu;

public record TradeActionPayload(Action action, int value) implements CustomPacketPayload {

    public enum Action {

        SELECT,

        EXCHANGE
    }

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "trade_action");

    public static final StreamCodec<FriendlyByteBuf, TradeActionPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                        buf.writeByte(payload.action.ordinal());
                        buf.writeVarInt(payload.value);
                    },
                    buf -> {

                        Action[] actions = Action.values();
                        int ordinal = buf.readByte() & 0xFF;
                        Action action = ordinal < actions.length ? actions[ordinal] : Action.EXCHANGE;
                        return new TradeActionPayload(action, buf.readVarInt());
                    });
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static TradeActionPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void select(int index) {
        AWNetwork.sendToServer(new TradeActionPayload(Action.SELECT, index));
    }

    public static void exchange() {
        AWNetwork.sendToServer(new TradeActionPayload(Action.EXCHANGE, 0));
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
