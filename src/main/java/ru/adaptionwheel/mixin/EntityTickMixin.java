package ru.adaptionwheel.mixin;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.compat.EntityTickEvent;

/** 1.20.2 has no entity tick event; post one after every Entity.tick(). */
@Mixin(Entity.class)
public abstract class EntityTickMixin {
    @Inject(method = "tick", at = @At("RETURN"))
    private void adaptonwheelPostEntityTick(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new EntityTickEvent((Entity) (Object) this));
    }
}
