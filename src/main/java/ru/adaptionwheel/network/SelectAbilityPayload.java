package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.AbilityDispatch;

/**
 * Client -&gt; server: the player clicked an ability card in the wheel menu.
 *
 * <p>Intent only. The server checks that the id is registered and that the player still qualifies
 * for it, then writes the choice into the attachment and syncs it back. The client also updates its
 * local selection optimistically so the highlight moves on the same frame.
 */
public record SelectAbilityPayload(String id) {


        public static void encode(SelectAbilityPayload payload, FriendlyByteBuf buf) {
        buf.writeUtf(payload.id() == null ? "" : payload.id());
    }

    public static SelectAbilityPayload decode(FriendlyByteBuf buf) {
        return new SelectAbilityPayload(buf.readUtf());
    }



    public static void send(String id) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(new SelectAbilityPayload(id));
    }

    public static void handle(SelectAbilityPayload payload, ServerPlayer player) {
        AbilityDispatch.select(player, payload.id());
    }
}
