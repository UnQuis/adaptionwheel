package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.network.AWPacket;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.menu.TradeMenu;
import ru.adaptionwheel.menu.TradeMenu.TradePrice;

import java.util.ArrayList;
import java.util.List;

public record TradeSyncPayload(List<String> candidates, List<TradePrice> prices, int selectedIndex,
                                boolean offeringAccepted) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(AdaptionWheel.MODID, "trade_sync");

    private static final int MAX_ROWS = 256;

    

    public static TradeSyncPayload decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
                        List<String> candidates = new ArrayList<>(Math.max(0, Math.min(size, MAX_ROWS)));
                        for (int i = 0; i < size; i++) {
                            candidates.add(buf.readUtf(256));
                        }
                        int priceCount = buf.readVarInt();
                        List<TradePrice> prices = new ArrayList<>(Math.max(0, Math.min(priceCount, MAX_ROWS)));
                        for (int i = 0; i < priceCount; i++) {
                            prices.add(new TradePrice(buf.readVarInt(), buf.readVarInt()));
                        }
                        int selectedIndex = buf.readVarInt();
                        return new TradeSyncPayload(candidates, prices, selectedIndex, buf.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.candidates.size());
                        for (String concept : this.candidates) {
                            buf.writeUtf(concept, 256);
                        }

                        buf.writeVarInt(this.prices.size());
                        for (TradePrice price : this.prices) {
                            buf.writeVarInt(price.items());
                            buf.writeVarInt(price.xp());
                        }
                        buf.writeVarInt(this.selectedIndex);
                        buf.writeBoolean(this.offeringAccepted);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }


    public static void send(ServerPlayer player, TradeMenu menu) {
        AWPacket.sendToPlayer(player, new TradeSyncPayload(menu.candidates(),
                menu.prices(), menu.selectedIndex(), menu.isOfferingAccepted()));
    }

    public static void apply(TradeSyncPayload payload) {
        LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof TradeMenu menu) {
            menu.acceptSync(payload.candidates(), payload.prices(), payload.selectedIndex(),
                    payload.offeringAccepted());
        }
    }
}
