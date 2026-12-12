package ru.adaptionwheel.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.client.render.slash.CursedSlashRenderer;
import ru.adaptionwheel.client.render.slash.SpatialRiftRenderer;
import ru.adaptionwheel.entity.ModEntities;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class ModRenderers {

    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(AdaptionWheel.MODID);

    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERERS =
            DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, AdaptionWheel.MODID);

    static {
        ENTITY_RENDERERS.registerRenderer(ModEntities.CURSED_SLASH, CursedSlashRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ModEntities.DISCIPLE, DiscipleRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ModEntities.SPATIAL_RIFT, SpatialRiftRenderer::new);

        SPECIAL_MODEL_RENDERERS.register("sword_of_extermination",
                () -> SwordOfExterminationSpecialRenderer.Unbaked.MAP_CODEC);
    }

    private ModRenderers() {
    }

    /** Called from the mod constructor on the client. */
    public static void init(IEventBus modEventBus) {
        ENTITY_RENDERERS.register(modEventBus);
        SPECIAL_MODEL_RENDERERS.register(modEventBus);
    }

    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(
                Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "sword_of_extermination_mesh"),
                new SwordOfExterminationSpecialRenderer.MeshReloadListener()
        );
        event.addListener(
                Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "dharma_chakra_mesh"),
                new WheelRenderer.MeshReloadListener()
        );
    }
}
