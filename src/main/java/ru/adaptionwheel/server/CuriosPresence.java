package ru.adaptionwheel.server;

import net.neoforged.fml.ModList;

/** Curios has no 1.21.2 build; its API stays on the classpath but the mod may be absent. */
public final class CuriosPresence {
    private CuriosPresence() {
    }

    public static boolean loaded() {
        return ModList.get().isLoaded("curios");
    }
}
