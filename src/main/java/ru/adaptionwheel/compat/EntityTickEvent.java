package ru.adaptionwheel.compat;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;

/** 1.20.2 stand-in for the later EntityTickEvent, posted from EntityTickMixin. */
public final class EntityTickEvent extends Event {
    public final Entity player;

    public EntityTickEvent(Entity entity) {
        this.player = entity;
    }
}
