package ru.adaptionwheel.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import java.util.Set;
import org.joml.Vector3f;

/**
 * 1.21.5 replaced the BEWLR item-renderer hook with SpecialModelRenderer; this shim keeps the
 * 1.21.1 renderByItem shape so the sword's 3D blade code stays intact.
 */
public abstract class BlockEntityWithoutLevelRenderer implements SpecialModelRenderer<ItemStack> {
    @Override
    public ItemStack extractArgument(ItemStack stack) { return stack; }

    @Override
    public void getExtents(Set<Vector3f> extents) { extents.add(new Vector3f(0f, 0f, 0f)); }

    @Override
    public void render(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay, boolean hasModel) {
        renderByItem(stack, context, pose, buffers, packedLight, packedOverlay);
    }

    public abstract void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                      MultiBufferSource buffers, int packedLight, int packedOverlay);
}
