package ru.adaptionwheel.client;

import net.minecraft.client.gui.screens.Screen;

/** Minimal compile-safe stub for 26.3 smoke integration. */
public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static boolean isCurioScreen(Screen screen) {
        return false;
    }

    public static int curioPanelWidth(Screen screen) {
        return 0;
    }

    public static boolean buttonAvailable() {
        return false;
    }

    public static int buttonX() {
        return 24;
    }

    public static int buttonY() {
        return 6;
    }

    public static void openCurios() {
    }
}
