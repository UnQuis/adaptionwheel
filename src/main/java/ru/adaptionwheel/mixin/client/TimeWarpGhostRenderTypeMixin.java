package ru.adaptionwheel.mixin.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.client.TimeWarpAfterimages;

/**
 * Ghost afterimages are drawn with a modulated alpha, and the cutout type the game picks by default
 * discards a pixel as soon as its alpha drops below the cutoff — the ghost would disappear instead of fading.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class TimeWarpGhostRenderTypeMixin {

    @Inject(
            method = "getRenderType(Lnet/minecraft/world/entity/LivingEntity;ZZZ)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void adaptionwheel$translucentGhost(LivingEntity entity, boolean visible, boolean bodyVisible,
                                                boolean invisible, CallbackInfoReturnable<RenderType> cir) {
        if (TimeWarpAfterimages.isDrawingGhost()) {
            cir.setReturnValue(RenderType.entityTranslucentCull(
                    ((EntityRenderer<LivingEntity>) (Object) this).getTextureLocation(entity)));
        }
    }
}
