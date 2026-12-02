package ru.adaptionwheel.mixin.client;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.adaptionwheel.client.TimeWarpClient;

/** Substitute partialTick for one entity during extraction (1.21.11 render-state flow). */
@Mixin(LevelRenderer.class)
public abstract class TimeWarpPartialTickMixin {

    @ModifyVariable(method = "extractEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float adaptionwheel$warpPartial(float partialTick, Entity entity) {
        return TimeWarpClient.parcialPara(entity, partialTick);
    }
}
