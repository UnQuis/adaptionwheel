package ru.adaptionwheel.network;
import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientCache;

import java.util.List;

/**
 * Server -&gt; client: the contents of the adapted player's cache.
 *
 * <p>The cache lives in the player attachment, not in a menu, so a container screen showing it
 * cannot read it out of the menu the way it reads the player's own inventory. This is the mirror
 * that makes the overlay possible, and it is sent whenever a container opens (which is exactly
 * when the overlay is about to be drawn) rather than on a timer.
 */
public record CacheSyncPayload(List<ItemStack> stacks) {


        public static void encode(CacheSyncPayload payload, FriendlyByteBuf buf) {
        buf.writeCollection(payload.stacks(), FriendlyByteBuf::writeItem);
    }

    public static CacheSyncPayload decode(FriendlyByteBuf buf) {
        return new CacheSyncPayload(buf.readCollection(java.util.ArrayList::new, FriendlyByteBuf::readItem));
    }



    public static void send(ServerPlayer player, List<ItemStack> stacks) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new CacheSyncPayload(List.copyOf(stacks)));
    }

    public static void apply(CacheSyncPayload payload) {
        ClientCache.set(payload.stacks());
    }
}
