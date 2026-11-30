package ru.adaptionwheel.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.adaptionwheel.compat.BlockDropsEvent;

import java.util.ArrayList;
import java.util.List;

/** Posts a BlockDropsEvent-compatible hook on Minecraft versions without NeoForge's own. */
@Mixin(Block.class)
public abstract class BlockDropsMixin {
    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void adaptonwheelModifyDrops(BlockState state, ServerLevel level, BlockPos pos,
                                                 BlockEntity blockEntity, Entity breaker, ItemStack tool,
                                                 CallbackInfoReturnable<List<ItemStack>> cir) {
        if (breaker == null) return;
        List<ItemEntity> entities = new ArrayList<>();
        for (ItemStack stack : cir.getReturnValue()) {
            if (!stack.isEmpty()) {
                ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
                entity.setDefaultPickUpDelay();
                entities.add(entity);
            }
        }
        BlockDropsEvent event = new BlockDropsEvent(breaker, state, entities);
        NeoForge.EVENT_BUS.post(event);
        List<ItemStack> result = new ArrayList<>();
        for (ItemEntity entity : event.getDrops()) result.add(entity.getItem());
        cir.setReturnValue(result);
        int xp = event.getDroppedExperience();
        if (xp > 0) {
            level.addFreshEntity(new ExperienceOrb(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, xp));
        }
    }
}
