package ru.adaptionwheel.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.category.FistTiers;

@EventBusSubscriber(modid = AdaptionWheel.MODID)
public final class SynergyHooks {

    /** Set by the BreakEvent and consumed by the popResource mixin in the same tick and thread. */
    public static final ThreadLocal<ServerPlayer> BREAKER = new ThreadLocal<>();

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

    /**
     * 1.20.4 fires no BlockDropsEvent. The BreakEvent marks the breaker; the mixin rewrites each
     * popResource stack, which is the same point vanilla uses to spawn block drops.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        BREAKER.remove();
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (!SynergyEffects.isActive(player, ru.adaptionwheel.category.Synergies.GOLIATH)) {
            return;
        }
        if (!FistTiers.usableWith(player.getMainHandItem(), event.getState())) {
            return;
        }
        BREAKER.set(player);
    }
}
