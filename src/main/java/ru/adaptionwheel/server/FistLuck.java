package ru.adaptionwheel.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.FistTiers;
import ru.adaptionwheel.config.AdaptionConfig;
import ru.adaptionwheel.data.PlayerAdaption;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class FistLuck {

    private FistLuck() {
    }

    public static int multiplier(ru.adaptionwheel.category.FistTiers unused, ServerPlayer player, BlockState state) {
        return multiplier(player, state);
    }

    public static int multiplier(ServerPlayer player, BlockState state) {
        if (!AdaptionConfig.FIST_LUCK_ENABLED.get() || !state.is(FistTiers.luckTag())) return 1;
        PlayerAdaption data = AdaptionEvents.dataOf(player);
        int tier = FistMastery.currentTier(data);
        int multiplier = FistTiers.luckMultiplier(
                tier >= 0 && data.isEnabled(FistTiers.concept(tier)) ? tier : -1);
        return Math.max(1, multiplier);
    }

    public static void onDrops(ServerPlayer player, BlockState state, List<ItemEntity> drops) {
        if (!AdaptionConfig.FIST_LUCK_ENABLED.get() || !state.is(FistTiers.luckTag())) return;
        PlayerAdaption data = AdaptionEvents.dataOf(player);
        int tier = FistMastery.currentTier(data);
        int multiplier = FistTiers.luckMultiplier(
                tier >= 0 && data.isEnabled(FistTiers.concept(tier)) ? tier : -1);
        if (multiplier <= 1 || drops.isEmpty()) return;
        multiplyDrops(drops, multiplier);
    }

    private static void multiplyDrops(List<ItemEntity> drops, int multiplier) {
        List<ItemEntity> originals = new ArrayList<>(drops);
        List<ItemEntity> result = new ArrayList<>(originals.size());
        for (ItemEntity drop : originals) {
            ItemStack stack = drop.getItem();
            if (stack.isEmpty()) {
                result.add(drop);
                continue;
            }
            int cap = Math.max(1, stack.getMaxStackSize());
            long total = (long) stack.getCount() * multiplier;
            boolean first = true;
            while (total > 0) {
                int count = (int) Math.min(cap, total);
                total -= count;
                ItemStack part = stack.copyWithCount(count);
                if (first) {

                    drop.setItem(part);
                    result.add(drop);
                    first = false;
                } else {
                    result.add(copyNear(drop, part));
                }
            }
        }
        drops.clear();
        drops.addAll(result);
    }

    private static ItemEntity copyNear(ItemEntity original, ItemStack stack) {
        ItemEntity copy = new ItemEntity(original.level(), original.getX(), original.getY(),
                original.getZ(), stack);
        copy.setDeltaMovement(original.getDeltaMovement());
        copy.setDefaultPickUpDelay();
        return copy;
    }
}
