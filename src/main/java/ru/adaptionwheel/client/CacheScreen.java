package ru.adaptionwheel.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import ru.adaptionwheel.menu.CacheMenu;
import ru.adaptionwheel.server.CacheService;

/**
 * The adapted inventory screen: the vanilla inventory, unchanged and in its usual place, with the
 * cache extension below it (or beside it when the window is too short).
 *
 * <p>The recipe book and the status-effect column are vanilla's own: this screen extends the same
 * {@link AbstractRecipeBookScreen} the inventory does and renders {@link EffectsInInventory}, so
 * replacing the inventory with the cache does not silently take either away. The curio button is
 * added by hand because Curios installs its own only into the vanilla {@code InventoryScreen}.
 */
public class CacheScreen extends AbstractRecipeBookScreen<CacheMenu> {

    private final EffectsInInventory effects = new EffectsInInventory(this);

    @Nullable
    private ImageButton curiosButton;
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
        // Pick the layout before super.init(), which centres the panel using imageWidth/imageHeight.
        sideLayout = height < CacheService.PANEL_HEIGHT + 16;
        imageWidth = sideLayout ? CacheService.SIDE_WIDTH : CacheService.PANEL_WIDTH;
        imageHeight = sideLayout ? CacheService.SIDE_HEIGHT : CacheService.PANEL_HEIGHT;
        menu.relayoutCache(sideLayout);
        super.init();

        // Curios only adds its button to the vanilla screen, and this screen replaced it — so the
        // route into the curio slots is rebuilt here, at the corner the player configured.
        if (CuriosCompat.buttonAvailable()) {
            curiosButton = addRenderableWidget(new ImageButton(0, 0, 10, 10,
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
        buttonClicked = true;
        positionCuriosButton();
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

        graphics.blit(RenderType::guiTextured, INVENTORY_LOCATION, left, top, 0, 0, 176, 166, 256, 256);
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

    /** Coordinates here are relative to leftPos/topPos; renderBg's are absolute. */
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
        effects.render(graphics, mouseX, mouseY, partialTick);
        xMouse = (float) mouseX;
        yMouse = (float) mouseY;
    }

    @Override
    public boolean showsActiveEffects() {
        return effects.canSeeEffects();
    }

    @Override
    protected boolean isBiggerResultSlot() {
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (buttonClicked) {
            buttonClicked = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
