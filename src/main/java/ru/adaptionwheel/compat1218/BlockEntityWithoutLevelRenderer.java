package ru.adaptionwheel.compat1218;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 1.21.8 removed BEWLR; kept as a compile-time shim for the sword's custom renderer. */
public class BlockEntityWithoutLevelRenderer {
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
    }
}
