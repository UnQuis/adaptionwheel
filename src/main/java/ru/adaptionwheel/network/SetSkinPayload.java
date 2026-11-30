package ru.adaptionwheel.network;

import ru.adaptionwheel.compat.StackData;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.ModDataComponents;
import ru.adaptionwheel.data.WheelSkins;
import ru.adaptionwheel.server.AdaptionEvents;

public record SetSkinPayload(String skin) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "set_skin");

    public static final StreamCodec<FriendlyByteBuf, SetSkinPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.skin),
            buf -> new SetSkinPayload(buf.readUtf()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static SetSkinPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(String skin) {
        AWNetwork.sendToServer(new SetSkinPayload(skin));
    }

    public static void handle(SetSkinPayload payload, ServerPlayer player) {
        if (!WheelSkins.isValid(payload.skin())) {
            return;
        }
        AdaptionEvents.getWheelStack(player)
                .ifPresent(stack -> StackData.set(stack, ModDataComponents.WHEEL_SKIN, payload.skin()));
    }
}
