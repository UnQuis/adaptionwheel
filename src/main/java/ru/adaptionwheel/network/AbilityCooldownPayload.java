package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;

/**
 * Server -&gt; owner: an ability just went on cooldown.
 *
 * <p>The cooldown lives on the server, so without this the HUD card would claim the ability is
 * ready while every press is refused — the exact shape of bug this mod keeps writing down. The
 * packet carries the id and the length rather than an absolute time, because the two sides do not
 * share a clock.
 */
public record AbilityCooldownPayload(String id, int ticks) {


        public static void encode(AbilityCooldownPayload payload, FriendlyByteBuf buf) {
        buf.writeUtf(payload.id());
        buf.writeVarInt(payload.ticks());
    }

    public static AbilityCooldownPayload decode(FriendlyByteBuf buf) {
        return new AbilityCooldownPayload(buf.readUtf(), buf.readVarInt());
    }



    public static void send(ServerPlayer player, String id, int ticks) {
        if (ticks <= 0) {
            return;
        }
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new AbilityCooldownPayload(id, ticks));
    }

    public static void apply(AbilityCooldownPayload payload) {
        ru.adaptionwheel.client.ClientCooldowns.apply(payload);
    }
}
