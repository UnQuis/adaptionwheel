package ru.adaptionwheel.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.entity.ModEntities;
import ru.adaptionwheel.item.ModItems;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class ModRenderers {

    private ModRenderers() {
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CURSED_SLASH.get(), CursedSlashRenderer::new);
        event.registerEntityRenderer(ModEntities.DISCIPLE.get(), DiscipleRenderer::new);
        event.registerEntityRenderer(ModEntities.SPATIAL_RIFT.get(), SpatialRiftRenderer::new);
    }

    /**
     * The sword is a 3D blade drawn by its own renderer, not a baked item model: its placement is
     * relative to the arm, which a display transform cannot express.
     */
    @EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ItemExtensions {
        @SubscribeEvent
        public static void register(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
            event.enqueueWork(() -> ModItems.SWORD_OF_EXTERMINATION.get().initializeClient(
                    new java.util.function.Consumer<IClientItemExtensions>() {
                        @Override
                        public void accept(IClientItemExtensions extensions) {
                            // The consumer installs the object passed to it as the item's render properties.
                            // getCustomRenderer is the only extension the sword needs.
                            extensions.getCustomRenderer();
                        }
                    }));
        }
    }

    @EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Screens {
        @SubscribeEvent
        public static void register(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                net.minecraft.client.gui.screens.MenuScreens.register(
                        ru.adaptionwheel.menu.ModMenus.RESONANCE_ALTAR_TRADE.get(),
                        ru.adaptionwheel.TradeScreen::new);
                net.minecraft.client.gui.screens.MenuScreens.register(
                        ru.adaptionwheel.menu.ModMenus.CACHE.get(), CacheScreen::new);
            });
        }
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SwordOfExterminationRenderer.MeshReloadListener());
    }
}
