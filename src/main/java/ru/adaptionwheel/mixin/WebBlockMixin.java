package ru.adaptionwheel.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.SurfaceAdaptations;

@Mixin(WebBlock.class)
public abstract class WebBlockMixin {

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$gentlerWeb(BlockState state, Level level, BlockPos pos, Entity entity,
                                           net.minecraft.world.entity.InsideBlockEffectApplier applier, CallbackInfo ci) {
        if (entity instanceof LivingEntity living && SurfaceAdaptations.movesThroughWebs(living)) {
            entity.makeStuckInBlock(state, new Vec3(0.5, 0.1, 0.5));
            ci.cancel();
        }
    }
}
