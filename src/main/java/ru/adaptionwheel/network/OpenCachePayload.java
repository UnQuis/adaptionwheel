package ru.adaptionwheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.Concepts;
import ru.adaptionwheel.config.AdaptionConfig;
import ru.adaptionwheel.menu.CacheMenuProvider;
import ru.adaptionwheel.server.AdaptionEvents;
import ru.adaptionwheel.server.CacheService;

public record OpenCachePayload() {

    public static final OpenCachePayload INSTANCE = new OpenCachePayload();


        public static void encode(OpenCachePayload payload, FriendlyByteBuf buf) {}

    public static OpenCachePayload decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }



    public static void send() {
        ru.adaptionwheel.network.AdaptionNetworking.CHANNEL.sendToServer(INSTANCE);
    }

    public static void handle(OpenCachePayload payload, ServerPlayer player) {
        var data = AdaptionEvents.dataOf(player);
        if (!AdaptionConfig.ENABLE_INVENTORY_ADAPTATION.get()
                || !data.isEnabled(Concepts.ENV_INVENTORY)
                || !data.active(Concepts.ENV_INVENTORY)
                || player.containerMenu != player.inventoryMenu) {
            return;
        }
        CacheService.pad(data);
        player.openMenu(new CacheMenuProvider());
    }
}
