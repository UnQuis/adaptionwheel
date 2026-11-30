package ru.adaptionwheel.mixin;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

/** 1.21.5 switched gametest assertion messages to Component; keep the 1.21.1 String call sites. */
@Mixin(GameTestHelper.class)
public class GameTestAssertMixin {
    public void assertTrue(boolean value, String message) {
        ((GameTestHelper) (Object) this).assertTrue(value, Component.literal(message));
    }
    public void assertFalse(boolean value, String message) {
        ((GameTestHelper) (Object) this).assertFalse(value, Component.literal(message));
    }
}
