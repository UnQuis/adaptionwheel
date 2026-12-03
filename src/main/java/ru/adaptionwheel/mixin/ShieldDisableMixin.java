package ru.adaptionwheel.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.adaptionwheel.SurfaceAdaptations;

@Mixin(Player.class)
public abstract class ShieldDisableMixin {

    /** 1.21.5 replaced disableShield with the blockUsingItem/BlocksAttacks path. */
    @Inject(method = "blockUsingItem", at = @At("HEAD"), cancellable = true)
    private void adaptionwheel$keepShield(ServerLevel level, LivingEntity attacker, CallbackInfo ci) {
        if (SurfaceAdaptations.keepsShieldUp((Player) (Object) this)) {
            ci.cancel();
        }
    }
}
