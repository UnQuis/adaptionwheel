package ru.adaptionwheel.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.client.SeaEyeFog;

@Mixin(FogRenderer.class)
public abstract class FogColorMixin {

    /** 1.21.9 asks one private method for both the fog colour and the fog distances. */
    @Inject(method = "getFogType", at = @At("HEAD"), cancellable = true)
    private static void adaptionwheel$seaEye(Camera camera, boolean respectBossFog,
                                             CallbackInfoReturnable<FogType> cir) {
        FogType reported = camera.getFluidInCamera();
        if (SeaEyeFog.suppresses(reported)) {
            cir.setReturnValue(reported == FogType.NONE ? FogType.NONE : FogType.ATMOSPHERIC);
        }
    }
}
