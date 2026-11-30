package ru.adaptionwheel.network;
import net.minecraft.network.FriendlyByteBuf;

import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.menu.TradeMenu;
import ru.adaptionwheel.menu.TradeMenu.TradePrice;

import java.util.ArrayList;
import java.util.List;

public record TradeSyncPayload(List<String> candidates, List<TradePrice> prices, int selectedIndex,
                                boolean offeringAccepted) {


    private static final int MAX_ROWS = 256;

        public static void encode(TradeSyncPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.candidates.size());
                for (String concept : payload.candidates) {
                    buf.writeUtf(concept, 256);
                }

                buf.writeVarInt(payload.prices.size());
                for (TradePrice price : payload.prices) {
                    buf.writeVarInt(price.items());
                    buf.writeVarInt(price.xp());
                }
                buf.writeVarInt(payload.selectedIndex);
                buf.writeBoolean(payload.offeringAccepted);
    }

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



    public static void send(ServerPlayer player, TradeMenu menu) {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new TradeSyncPayload(menu.candidates(),
                menu.prices(), menu.selectedIndex(), menu.isOfferingAccepted()));
    }

    public static void apply(TradeSyncPayload payload) {
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null
                && player.containerMenu instanceof TradeMenu menu) {
            menu.acceptSync(payload.candidates(), payload.prices(), payload.selectedIndex(),
                    payload.offeringAccepted());
        }
    }
}
