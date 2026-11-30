package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import ru.adaptionwheel.compat.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import ru.adaptionwheel.network.AWNetwork;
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
public record CacheSyncPayload(List<ItemStack> stacks) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "cache_sync");

    public static final StreamCodec<FriendlyByteBuf, CacheSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeCollection(p.stacks(), FriendlyByteBuf::writeItem),
            buf -> new CacheSyncPayload(buf.readCollection(java.util.ArrayList::new, FriendlyByteBuf::readItem)));
    @Override
    public void write(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static CacheSyncPayload decode(FriendlyByteBuf buf) {
        return STREAM_CODEC.decode(buf);
    }

    public static void send(ServerPlayer player, List<ItemStack> stacks) {
        AWNetwork.sendToPlayer(player, new CacheSyncPayload(List.copyOf(stacks)));
    }

    public static void apply(CacheSyncPayload payload) {
        ClientCache.set(payload.stacks());
    }
}
