package ru.adaptionwheel.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.client.slashcut.CapturaCorpo;

/**
 * 1.21.9+ render-state flow: extraction produces state, submission renders it. Capture/hide is
 * bridged by mapping state->entity at extraction and checking it at submission.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "extractEntity", at = @At("RETURN"))
    private <E extends Entity> void adaptionwheel$mapState(E entity, float partialTick,
            CallbackInfoReturnable<EntityRenderState> cir) {
        EntityRenderState state = cir.getReturnValue();
        if (state != null && entity instanceof LivingEntity living) {
            CapturaCorpo.mapState(state, living);
        }
    }

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private <S extends EntityRenderState> void adaptionwheel$beginCapture(S state, CameraRenderState cam,
            double x, double y, double z, PoseStack pose, SubmitNodeCollector collector, CallbackInfo ci) {
        LivingEntity entity = CapturaCorpo.entityFor(state);
        if (entity != null && CapturaCorpo.isHidden(entity.getId())) {
            CapturaCorpo.end();
            ci.cancel();
            return;
        }
        CapturaCorpo.begin(entity);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private <S extends EntityRenderState> void adaptionwheel$endCapture(S state, CameraRenderState cam,
            double x, double y, double z, PoseStack pose, SubmitNodeCollector collector, CallbackInfo ci) {
        CapturaCorpo.end();
    }
}
