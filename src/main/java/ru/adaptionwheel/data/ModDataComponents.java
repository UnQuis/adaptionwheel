package ru.adaptionwheel.data;

import ru.adaptionwheel.compat.ComponentKey;

/** Keys for the NBT-backed data that 1.20.5+ would store as data components. */
public final class ModDataComponents {
    public static final ComponentKey<WheelData> WHEEL_DATA = new ComponentKey<>("wheel_data");
    public static final ComponentKey<Boolean> SWORD_MODE = new ComponentKey<>("sword_mode");
    public static final ComponentKey<String> WHEEL_SKIN = new ComponentKey<>("wheel_skin");

    private ModDataComponents() { }
}
