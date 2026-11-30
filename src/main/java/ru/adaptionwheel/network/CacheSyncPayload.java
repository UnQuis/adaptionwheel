package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.ClientCache;

import java.util.ArrayList;
import java.util.List;

/** Server -> client: the contents of the adapted player's cache. */
public record CacheSyncPayload(List<ItemStack> stacks) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "cache_sync");

    public static CacheSyncPayload decode(FriendlyByteBuf buf) {
        int count = Math.max(0, Math.min(buf.readVarInt(), 128));
        List<ItemStack> stacks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            stacks.add(buf.readItem());
        }
        return new CacheSyncPayload(stacks);
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.stacks.size());
        for (ItemStack stack : this.stacks) {
            buf.writeItem(stack);
        }
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public static void send(ServerPlayer player, List<ItemStack> stacks) {
        AWPacket.sendToPlayer(player, new CacheSyncPayload(List.copyOf(stacks)));
    }

    public static void apply(CacheSyncPayload payload) {
        ClientCache.set(payload.stacks());
    }
}
