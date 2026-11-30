package ru.adaptionwheel.compat1218;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** 1.21.8 folded this class into InventoryScreen/EffectsInInventory. */
public abstract class EffectRenderingInventoryScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    public static final ResourceLocation INVENTORY_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");

    protected int inventoryLabelY;
    protected int titleLabelY;

    protected EffectRenderingInventoryScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
