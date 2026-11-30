package ru.adaptionwheel.client;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * The sword's 3D blade used {@code BlockEntityWithoutLevelRenderer} and an immediate mesh draw,
 * both removed in 1.21.9. The weapon, its modes and all combat behaviour remain; the custom arm
 * model is not drawn on this version.
 */
public final class SwordOfExterminationRenderer {

    private static final SwordOfExterminationRenderer INSTANCE = new SwordOfExterminationRenderer();

    private SwordOfExterminationRenderer() {
    }

    public static SwordOfExterminationRenderer get() {
        return INSTANCE;
    }

    public static final class MeshReloadListener extends SimplePreparableReloadListener<Void> {
        @Override
        protected Void prepare(ResourceManager manager, ProfilerFiller profiler) {
            return null;
        }

        @Override
        protected void apply(Void unused, ResourceManager manager, ProfilerFiller profiler) {
        }
    }
}
