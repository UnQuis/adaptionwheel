package ru.adaptionwheel.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import ru.adaptionwheel.AdaptionWheel;

/** NeoForge 21.2 puts these registration events on the mod bus, not the game bus. */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class WheelRendererModBus {
    private WheelRendererModBus() {
    }

    @SubscribeEvent
    public static void onReloadListeners(RegisterClientReloadListenersEvent event) {
        WheelRenderer.registerReloadListener(event);
    }

    @SubscribeEvent
    public static void onShaders(RegisterShadersEvent event) {
        WheelRenderer.registerShaders(event);
    }
}
