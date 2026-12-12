package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.adaptionwheel.client.TimeWarpClient;

/** Substitute partialTick for time-warped entities during render-state extraction (26.3). */
@Mixin(EntityRenderDispatcher.class)
public abstract class TimeWarpPartialTickMixin {

    @ModifyVariable(method = "extractEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float adaptionwheel$warpPartial(float partialTick, Entity entity) {
        return TimeWarpClient.parcialPara(entity, partialTick);
    }
}
