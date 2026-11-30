package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.data.PlayerAdaption;
import ru.adaptionwheel.server.AdaptionEvents;

public record ToggleAdaptationPayload(String concept) {


        public static void encode(ToggleAdaptationPayload payload, FriendlyByteBuf buf) {
        buf.writeUtf(payload.concept);
    }

    public static ToggleAdaptationPayload decode(FriendlyByteBuf buf) {
        return new ToggleAdaptationPayload(buf.readUtf());
    }



    public static void send(String concept) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new ToggleAdaptationPayload(concept));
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
