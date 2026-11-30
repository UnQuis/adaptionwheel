package ru.adaptionwheel.client;

public final class CuriosPresence {
    public static boolean loaded() {
        return net.minecraftforge.fml.ModList.get().isLoaded("curios");
    }
    private CuriosPresence() {}
}
