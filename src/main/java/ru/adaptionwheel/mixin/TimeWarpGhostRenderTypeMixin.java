package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.client.TimeWarpAfterimages;

/**
 * Ghost afterimages are drawn with modulated alpha; use translucent render type on 26.3.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class TimeWarpGhostRenderTypeMixin {

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$translucentGhost(LivingEntityRenderState state, boolean visible, boolean bodyVisible,
                                                boolean invisible, CallbackInfoReturnable<RenderType> cir) {
        if (TimeWarpAfterimages.isDrawingGhost()) {
            cir.setReturnValue(RenderTypes.entityTranslucentCull(
                    ((LivingEntityRenderer) (Object) this).getTextureLocation(state)));
        }
    }
}
