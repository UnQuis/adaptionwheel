package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.ByteBufCodecs;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWNetwork;
import ru.adaptionwheel.AdaptionWheel;

/**
 * Server -&gt; owner: an ability just went on cooldown.
 *
 * <p>The cooldown lives on the server, so without this the HUD card would claim the ability is
 * ready while every press is refused — the exact shape of bug this mod keeps writing down. The
 * packet carries the id and the length rather than an absolute time, because the two sides do not
 * share a clock.
 */
public record AbilityCooldownPayload(String abilityId, int ticks) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "ability_cooldown");

    public static final StreamCodec<FriendlyByteBuf, AbilityCooldownPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, AbilityCooldownPayload::abilityId,
                    ByteBufCodecs.VAR_INT, AbilityCooldownPayload::ticks,
                    AbilityCooldownPayload::new);
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static AbilityCooldownPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(ServerPlayer player, String abilityId, int ticks) {
        if (ticks <= 0) {
            return;
        }
        AWNetwork.sendToPlayer(player, new AbilityCooldownPayload(abilityId, ticks));
    }

    public static void apply(AbilityCooldownPayload payload) {
        ru.adaptionwheel.client.ClientCooldowns.apply(payload);
    }
}
