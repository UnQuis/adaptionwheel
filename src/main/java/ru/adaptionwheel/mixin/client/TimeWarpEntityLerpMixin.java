package ru.adaptionwheel.mixin.client;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.client.TimeWarpClient;

/**
 * Applies a move packet to a warped entity at once instead of queuing interpolation steps.
 *
 * <p>The client skips most ticks of a slowed entity, so vanilla's multi-tick lerp would move it in
 * visible jumps. Snapping to the packet's position immediately lets the existing render
 * interpolation spread that one step over the whole warped interval.
 */
@Mixin(Entity.class)
public abstract class TimeWarpEntityLerpMixin {

    @Inject(method = "lerpPositionAndRotationStep", at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$warpLerp(int steps, double x, double y, double z,
                                        double yRot, double xRot, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (!TimeWarpClient.afeta(entity)) {
            return;
        }
        entity.setOldPosAndRot();
        entity.setPos(x, y, z);
        entity.setYRot((float) yRot);
        entity.setXRot((float) xRot);
        ci.cancel();
    }
}
