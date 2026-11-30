package ru.adaptionwheel.server;

import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.level.BlockEvent;
import ru.adaptionwheel.AdaptionWheel;

import java.util.List;

/**
 * 1.20.x has no BlockDropsEvent. BreakEvent fires before drops exist, so the drop effects run on a
 * one-tick delayed task over the ItemEntities actually spawned at the broken block.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class BlockDropsCompat {
    private BlockDropsCompat() {}

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockState state = event.getState();
        net.minecraft.core.BlockPos pos = event.getPos();
        int luck = FistLuck.multiplier(player, state);
        if (luck > 1) event.setExpToDrop(event.getExpToDrop() * luck);
        level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> {
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(2.0));
            FistLuck.onDrops(player, state, drops);
            SynergyHooks.onDrops(player, state, drops);
        }));
    }
}
