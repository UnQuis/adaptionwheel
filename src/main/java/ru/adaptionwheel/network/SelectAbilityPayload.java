package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.AbilityDispatch;

/**
 * Client -&gt; server: the player clicked an ability card in the wheel menu.
 *
 * <p>Intent only. The server checks that the id is registered and that the player still qualifies
 * for it, then writes the choice into the attachment and syncs it back. The client also updates its
 * local selection optimistically so the highlight moves on the same frame.
 */
public record SelectAbilityPayload(String abilityId) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "select_ability");

    public static final StreamCodec<FriendlyByteBuf, SelectAbilityPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.abilityId() == null ? "" : payload.abilityId()),
            buf -> new SelectAbilityPayload(buf.readUtf()));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static SelectAbilityPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(String id) {
        AWNetwork.sendToServer(new SelectAbilityPayload(id));
    }

    public static void handle(SelectAbilityPayload payload, ServerPlayer player) {
        AbilityDispatch.select(player, payload.abilityId());
    }
}
