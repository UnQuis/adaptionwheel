package ru.adaptionwheel.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.client.TimeWarpClient;

/**
 * Applies a move packet to a warped entity at once instead of queuing interpolation steps.
 *
 * <p>26.3 replaced {@code LivingEntity#lerpTo} with {@code Entity#moveOrInterpolateTo(PositionPath,
 * yRot, xRot, hasRotation)}; every shorter overload delegates to this one. The client skips most
 * ticks of a slowed entity, so vanilla interpolation would move it in visible jumps: setting
 * {@code oldPos} and the new position immediately lets render interpolation spread that one step
 * over the whole warped interval.
 */
@Mixin(Entity.class)
public abstract class TimeWarpEntityLerpMixin {

    @Inject(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V",
            at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$warpLerp(PositionPath position, float yRot, float xRot, boolean hasRotation,
                                        CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (!TimeWarpClient.afeta(entity)) {
            return;
        }
        entity.setOldPosAndRot();
        if (position != null) {
            entity.setPos(position.endPosition());
        }
        if (hasRotation) {
            entity.setYRot(yRot);
            entity.setXRot(xRot);
        }
        ci.cancel();
    }
}
