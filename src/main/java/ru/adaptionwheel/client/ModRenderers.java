package ru.adaptionwheel.client;

import ru.adaptionwheel.compat.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.entity.ModEntities;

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
    @SubscribeEvent
    public static void onRegisterSpecialModels(RegisterSpecialModelRendererEvent event) {
        event.register(ru.adaptionwheel.AdaptionWheel.id("sword"), SwordOfExterminationRenderer.CODEC);
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(ru.adaptionwheel.AdaptionWheel.id("sword_mesh"), new SwordOfExterminationRenderer.MeshReloadListener());
    }
}
