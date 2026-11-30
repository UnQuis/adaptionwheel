package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.server.CacheService;

/**
 * Client -&gt; server: a click on one of the cache slots drawn inside a container screen.
 *
 * <p>The cache is not a real {@code Slot} in those menus, so vanilla's own click pipeline cannot
 * reach it. The client therefore sends the intent — which cell, which button, shift or not — and the
 * server performs the move against the menu's carried stack. The carried stack is server-owned, so
 * this is the same authority split as every other payload here: the client asks, the server decides.
 */
public record CacheClickPayload(int index, int button, boolean shift) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "cache_click");

    

    public static CacheClickPayload decode(FriendlyByteBuf buf) {
        return new CacheClickPayload(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.index());
        buf.writeVarInt(this.button());
        buf.writeBoolean(this.shift());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void send(int index, int button, boolean shift) {
        AWPacket.sendToServer(new CacheClickPayload(index, button, shift));
    }

    public static void handle(CacheClickPayload payload, ServerPlayer player) {
        CacheService.click(player, payload.index(), payload.button(), payload.shift());
    }
}
