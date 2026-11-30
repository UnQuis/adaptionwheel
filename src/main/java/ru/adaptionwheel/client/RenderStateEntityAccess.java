package ru.adaptionwheel.client;

import net.minecraft.world.entity.LivingEntity;

/** The entity a living render state was extracted from (NeoForge 21.2 removed it from the event). */
public interface RenderStateEntityAccess {
    LivingEntity adaptionwheel$entity();

    void adaptionwheel$entity(LivingEntity entity);
}
