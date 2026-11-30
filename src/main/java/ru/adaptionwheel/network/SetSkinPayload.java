package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.ModDataComponents;
import ru.adaptionwheel.data.WheelSkins;
import ru.adaptionwheel.server.AdaptionEvents;

public record SetSkinPayload(String skin) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "set_skin");

    

    public static SetSkinPayload decode(FriendlyByteBuf buf) {
        return new SetSkinPayload(buf.readUtf());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.skin);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void send(String skin) {
        AWPacket.sendToServer(new SetSkinPayload(skin));
    }

    public static void handle(SetSkinPayload payload, ServerPlayer player) {
        if (!WheelSkins.isValid(payload.skin())) {
            return;
        }
        AdaptionEvents.getWheelStack(player)
                .ifPresent(stack -> ModDataComponents.setSkin(stack, payload.skin()));
    }
}
