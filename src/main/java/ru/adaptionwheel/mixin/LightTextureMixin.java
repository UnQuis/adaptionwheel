package ru.adaptionwheel.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.adaptionwheel.client.DarknessLightmap;

@Mixin(net.minecraft.client.renderer.LightTexture.class)
public class LightTextureMixin {

    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderPass;setUniform(Ljava/lang/String;[F)V", ordinal = 7), index = 1)
    private float[] adaptionwheel$liftDarkness(float[] original) {
        if (original.length > 0) {
            original[0] = DarknessLightmap.liftBrightness(original[0]);
        }
        return original;
    }
}
