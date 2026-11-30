package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientAdaption;

/**
 * Progress of the punching fist, kept separate from {@link FistProgressPayload} on purpose.
 *
 * <p>That packet feeds a HUD row that is gated on the BREAKING fist being unlocked and named after
 * its tier, so sending this feature's counters through it would draw the wrong fist's row — and
 * would draw it even for a player who has never unlocked the other one. Two fists, two rows.
 */
public record CombatFistProgressPayload(int done, int total, int tier) {


        public static void encode(CombatFistProgressPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.done);
                buf.writeVarInt(payload.total);
                buf.writeVarInt(payload.tier);
    }

    public static CombatFistProgressPayload decode(FriendlyByteBuf buf) {
        return new CombatFistProgressPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }



    public static void send(ServerPlayer player, int done, int total, int tier) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new CombatFistProgressPayload(done, total, tier));
    }

    public static void apply(CombatFistProgressPayload payload) {
        ClientAdaption.combatFistProgressDone = payload.done();
        ClientAdaption.combatFistProgressTotal = payload.total();
        ClientAdaption.combatFistProgressTier = payload.tier();
    }
}
