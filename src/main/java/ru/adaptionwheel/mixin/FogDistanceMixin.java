package ru.adaptionwheel.mixin;

import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;

/** The distance half is handled by FogColorMixin: 1.21.9 shares one fog-type lookup. */
@Mixin(FogRenderer.class)
public abstract class FogDistanceMixin {
}
