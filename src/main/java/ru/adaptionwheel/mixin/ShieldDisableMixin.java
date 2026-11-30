package ru.adaptionwheel.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.SurfaceAdaptations;

@Mixin(BlocksAttacks.class)
public abstract class ShieldDisableMixin {

    /** 1.21.9 moved the shield-break choke point from Player.disableShield() to this component. */
    @Inject(method = "disable", at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$keepShield(ServerLevel level, LivingEntity target, float seconds,
                                          ItemStack stack, CallbackInfo ci) {
        if (target instanceof Player player && SurfaceAdaptations.keepsShieldUp(player)) {
            ci.cancel();
        }
    }
}
