package ru.adaptionwheel.server;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.FistTiers;
import ru.adaptionwheel.config.AdaptionConfig;
import ru.adaptionwheel.data.PlayerAdaption;

@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class FistLuck {

    private FistLuck() {
    }

    /**
     * 1.20.4 has no BlockDropsEvent: vanilla spawns the drops after the BreakEvent, so this adds the
     * extra copies rather than rewriting a list that does not exist yet. Fortune and silk touch are
     * already baked into the same loot roll vanilla is about to make.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!AdaptionConfig.FIST_LUCK_ENABLED.get()) {
            return;
        }
        if (!(event.getPlayer() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState state = event.getState();
        if (!state.is(FistTiers.luckTag())) {
            return;
        }
        PlayerAdaption data = AdaptionEvents.dataOf(player);
        int tier = FistMastery.currentTier(data);
        int multiplier = FistTiers.luckMultiplier(
                tier >= 0 && data.isEnabled(FistTiers.concept(tier)) ? tier : -1);
        if (multiplier <= 1) {
            return;
        }

        BlockPos pos = event.getPos();
        for (ItemStack drop : Block.getDrops(state, level, pos, level.getBlockEntity(pos),
                player, player.getMainHandItem())) {
            for (int i = 1; i < multiplier; i++) {
                if (!drop.isEmpty()) {
                    ItemEntity extra = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5,
                            pos.getZ() + 0.5, drop.copy());
                    extra.setDefaultPickUpDelay();
                    level.addFreshEntity(extra);
                }
            }
        }
        event.setExpToDrop(event.getExpToDrop() * multiplier);
    }
}
