package ru.adaptionwheel.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import ru.adaptionwheel.AdaptionWheel;

@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class SynergyHooks {

    private SynergyHooks() {
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()) {
            return;
        }
        if (!(event.getNewTarget() instanceof ServerPlayer player)) {
            return;
        }
        if (SynergyEffects.refuseTarget(player, mob)) {
            event.setCanceled(true);
        }
    }

    public static void onDrops(ServerPlayer player, net.minecraft.world.level.block.state.BlockState state,
                               java.util.List<net.minecraft.world.entity.item.ItemEntity> drops) {
        if (player.level().isClientSide) return;
        if (!ru.adaptionwheel.category.FistTiers.usableWith(player.getMainHandItem(), state)) return;
        SynergyEffects.smeltDrops(player, drops);
    }
}
