package ru.adaptionwheel.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.server.SynergyEffects;
import ru.adaptionwheel.server.SynergyHooks;

/** Goliath smelts block drops at the point vanilla spawns them (1.20.4 has no BlockDropsEvent). */
@Mixin(Block.class)
public abstract class BlockDropSmeltMixin {

    @ModifyVariable(method = "popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"), argsOnly = true, index = 2)
    private static ItemStack aw$smeltDrop(ItemStack stack) {
        if (SynergyHooks.BREAKER.get() == null) {
            return stack;
        }
        ItemStack smelted = SynergyEffects.smeltedResult(stack);
        return smelted == null ? stack : smelted.copyWithCount(stack.getCount());
    }

    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At("TAIL"))
    private static void aw$clearBreaker( net.minecraft.world.level.block.state.BlockState state, Level level,
                                          BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity be,
                                          net.minecraft.world.entity.Entity entity, ItemStack tool,
                                          boolean dropXp, CallbackInfo ci) {
        SynergyHooks.BREAKER.remove();
    }
}
