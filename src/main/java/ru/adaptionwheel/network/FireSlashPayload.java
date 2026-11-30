package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;

public record FireSlashPayload() implements CustomPacketPayload {

    public static final FireSlashPayload INSTANCE = new FireSlashPayload();

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "fire_slash");

    public static final StreamCodec<FriendlyByteBuf, FireSlashPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static FireSlashPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send() {
        AWNetwork.sendToServer(INSTANCE);
    }

    public static void handle(FireSlashPayload payload, ServerPlayer player) {
        ru.adaptionwheel.server.SwordOfExterminationHandler.tryFireSlashes(player);
    }
}
