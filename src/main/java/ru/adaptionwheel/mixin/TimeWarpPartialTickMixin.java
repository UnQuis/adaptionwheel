package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.client.TimeWarpClient;

/**
 * Substitute partialTick for time-warped entities during render-state extraction (26.3).
 *
 * <p>Mixin can only capture target arguments that follow the modified one, and the entity precedes
 * partialTick, so the entity is remembered at HEAD and read back by the modifier.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class TimeWarpPartialTickMixin {

    @Unique
    private Entity adaptionwheel$warpEntity;

    @Inject(method = "extractEntity", at = @At("HEAD"))
    private void adaptionwheel$rememberEntity(Entity entity, float partialTick,
                                               CallbackInfoReturnable<EntityRenderState> cir) {
        this.adaptionwheel$warpEntity = entity;
    }

    @ModifyVariable(method = "extractEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float adaptionwheel$warpPartial(float partialTick) {
        Entity entity = this.adaptionwheel$warpEntity;
        return entity == null ? partialTick : TimeWarpClient.parcialPara(entity, partialTick);
    }
}
