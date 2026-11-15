package ru.adaptionwheel.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * Minimal compile-safe stub for 26.3 smoke integration.
 * Overlay rendering/input is intentionally disabled until 26.3 ScreenEvent/API parity is verified.
 */
public final class CacheOverlay {
    private CacheOverlay() {
    }

    public static boolean blocksOutsideClick(AbstractContainerScreen<?> screen, double mouseX, double mouseY) {
        return false;
    }
}
