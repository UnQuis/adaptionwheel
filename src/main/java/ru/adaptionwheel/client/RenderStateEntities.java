package ru.adaptionwheel.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** Bridges 1.21.5's render-state-only RenderLivingEvent back to the entity it came from. */
public final class RenderStateEntities {
    private static final Map<EntityRenderState, LivingEntity> ENTITIES = new WeakHashMap<>();

    private RenderStateEntities() {}
    public static void remember(EntityRenderState state, LivingEntity entity) { ENTITIES.put(state, entity); }
    public static LivingEntity get(EntityRenderState state) { return state == null ? null : ENTITIES.get(state); }
    public static void clear() { ENTITIES.clear(); }
}
