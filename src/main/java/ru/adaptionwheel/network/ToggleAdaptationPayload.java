package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.server.AdaptionEvents;

public record ToggleAdaptationPayload(String concept) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "toggle_adaptation");

    public static final StreamCodec<FriendlyByteBuf, ToggleAdaptationPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.concept),
            buf -> new ToggleAdaptationPayload(buf.readUtf()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static ToggleAdaptationPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(String concept) {
        AWNetwork.sendToServer(new ToggleAdaptationPayload(concept));
    }

    public static void handle(ToggleAdaptationPayload payload, ServerPlayer player) {
        String concept = payload.concept();
        if (concept == null || concept.isBlank() || concept.length() > 128) {
            return;
        }
        PlayerAdaption data = AdaptionEvents.dataOf(player);
        if (!data.isAdapted(concept) && data.level(concept) <= 0) {
            return;
        }
        data.toggleEnabled(concept);
        AdaptionEvents.syncAdaption(player, data, AdaptionEvents.isWearingWheel(player));
    }
}