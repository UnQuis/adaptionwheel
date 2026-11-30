package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.FistMastery;

public record FistInstabreakPayload(boolean active) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "fist_instabreak");

    

    public static FistInstabreakPayload decode(FriendlyByteBuf buf) {
        return new FistInstabreakPayload(buf.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.active);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void send(boolean active) {
        AWPacket.sendToServer(new FistInstabreakPayload(active));
    }

    public static void handle(FistInstabreakPayload payload, ServerPlayer player) {

        FistMastery.setInstabreak(player, payload.active());
    }
}
