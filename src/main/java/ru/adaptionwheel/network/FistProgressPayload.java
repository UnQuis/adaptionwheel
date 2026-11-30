package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

public record FistProgressPayload(int done, int total) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "fist_progress");

    

    public static FistProgressPayload decode(FriendlyByteBuf buf) {
        return new FistProgressPayload(buf.readVarInt(), buf.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.done);
                        buf.writeVarInt(this.total);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void send(ServerPlayer player, int done, int total) {
        AWPacket.sendToPlayer(player, new FistProgressPayload(done, total));
    }

    public static void apply(FistProgressPayload payload) {
        ClientAdaption.fistProgressDone = payload.done();
        ClientAdaption.fistProgressTotal = payload.total();
    }
}
