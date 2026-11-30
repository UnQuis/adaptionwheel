package ru.adaptionwheel.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import ru.adaptionwheel.menu.CacheMenu;
import ru.adaptionwheel.server.CacheService;

/**
 * The adapted inventory screen: the vanilla inventory, unchanged and in its usual place, with the
 * cache extension below it (or beside it when the window is too short).
 *
 * <p>1.21.5 folded the old EffectRenderingInventoryScreen behaviour into
 * {@link AbstractRecipeBookScreen} plus {@link EffectsInInventory}; the effects column is still
 * drawn, and the recipe book is owned by the superclass. The curio button is added by hand because
 * Curios only injects one into the vanilla {@link InventoryScreen}.
 */
public class CacheScreen extends AbstractRecipeBookScreen<CacheMenu> {

    private final EffectsInInventory effects = new EffectsInInventory(this);

    @Nullable
    private net.minecraft.client.gui.components.ImageButton curiosButton;
    private boolean sideLayout;
    private boolean buttonClicked;
    private float xMouse;
    private float yMouse;

    public CacheScreen(CacheMenu menu, Inventory inventory, Component title) {
        super(menu, new CraftingRecipeBookComponent(menu), inventory, title);
        this.titleLabelX = 97;
        this.inventoryLabelY = -100;
    }

    @Override
    protected void init() {
        // Pick the layout before super.init(), because AbstractContainerScreen centres the panel
        // using imageWidth/imageHeight.
        sideLayout = height < CacheService.PANEL_HEIGHT + 16;
        imageWidth = sideLayout ? CacheService.SIDE_WIDTH : CacheService.PANEL_WIDTH;
        imageHeight = sideLayout ? CacheService.SIDE_HEIGHT : CacheService.PANEL_HEIGHT;
        menu.relayoutCache(sideLayout);
        super.init();

        if (CuriosCompat.buttonAvailable()) {
            curiosButton = addRenderableWidget(new net.minecraft.client.gui.components.ImageButton(0, 0, 10, 10,
                    new WidgetSprites(CuriosCompat.BUTTON_SPRITE, CuriosCompat.BUTTON_SPRITE_HIGHLIGHTED),
                    button -> CuriosCompat.openCurios()));
            positionCuriosButton();
        }
    }

    @Override
    protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(leftPos + 104, topPos + 61);
    }

    @Override
    protected void onRecipeBookButtonClick() {
        positionCuriosButton();
        buttonClicked = true;
    }

    /** Keeps the curio button glued to the panel when the recipe book shifts it sideways. */
    private void positionCuriosButton() {
        if (curiosButton != null) {
            curiosButton.setPosition(leftPos + CuriosCompat.buttonX(), topPos + CuriosCompat.buttonY());
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;

        // The exact vanilla inventory texture and player preview.
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, INVENTORY_LOCATION,
                left, top, 0, 0, 176, 166, 256, 256);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                left + 26, top + 8, left + 75, top + 78, 30, 0.0625F,
                xMouse, yMouse, minecraft.player);

        if (sideLayout) {
            CachePanel.draw(graphics, left + CacheService.SIDE_CACHE_X,
                    top + CacheService.SIDE_CACHE_Y);
        } else {
            CachePanel.drawJoined(graphics, left, top + CacheService.VANILLA_HEIGHT);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 4210752, false);
        int labelX = sideLayout ? CacheService.SIDE_CACHE_X + 8 : 8;
        int labelY = sideLayout ? CacheService.SIDE_CACHE_Y + 4 : CacheService.CACHE_LABEL_Y;
        graphics.drawString(font, Component.translatable("adaptionwheel.gui.cache"),
                labelX, labelY, 4210752, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        effects.renderEffects(graphics, mouseX, mouseY);
        effects.renderTooltip(graphics, mouseX, mouseY);
        xMouse = (float) mouseX;
        yMouse = (float) mouseY;
    }

    @Override
    public boolean showsActiveEffects() {
        return effects.canSeeEffects();
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (buttonClicked) {
            buttonClicked = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ClickType type) {
        super.slotClicked(slot, slotId, mouseButton, type);
    }
}
