package ru.adaptionwheel.test.compat;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;

/** 1.21.8 changed gametest messages from String to Component. */
public final class TestCompat {

    private TestCompat() {
    }

    public static void assertTrue(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, Component.literal(message));
    }

    public static void assertFalse(GameTestHelper helper, boolean condition, String message) {
        helper.assertFalse(condition, Component.literal(message));
    }

    public static void fail(GameTestHelper helper, String message) {
        helper.fail(Component.literal(message));
    }
}
