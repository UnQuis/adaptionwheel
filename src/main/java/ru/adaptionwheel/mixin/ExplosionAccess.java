package ru.adaptionwheel.mixin;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.20.2 Explosion has no public centre/radius getters. */
@Mixin(Explosion.class)
public interface ExplosionAccess {
    @Accessor("x") double adaptonwheelX();
    @Accessor("y") double adaptonwheelY();
    @Accessor("z") double adaptonwheelZ();
    @Accessor("radius") float adaptonwheelRadius();
}
