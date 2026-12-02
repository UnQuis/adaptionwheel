package ru.adaptionwheel.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.adaptionwheel.client.DarknessLightmap;

@Mixin(net.minecraft.client.renderer.LightTexture.class)
public class LightTextureMixin {

    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 6), index = 0)
    private float adaptionwheel$liftDarkness(float original) {
        return DarknessLightmap.liftBrightness(original);
    }
}
