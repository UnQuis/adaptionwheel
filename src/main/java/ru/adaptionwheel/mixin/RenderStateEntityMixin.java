package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.client.RenderStateEntities;

@Mixin(LivingEntityRenderer.class)
public class RenderStateEntityMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void adaptionwheel$rememberEntity(LivingEntity entity, LivingEntityRenderState state,
                                              float partialTick, CallbackInfo ci) {
        RenderStateEntities.remember(state, entity);
    }
}
