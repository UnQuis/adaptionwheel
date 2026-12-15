package ru.adaptionwheel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import ru.adaptionwheel.AdaptionWheel;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class AdaptionKeybinds {

    public static final KeyMapping OPEN_SCREEN_KEY = new KeyMapping(
            "key.adaptionwheel.open_screen",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.adaptionwheel");

    public static final KeyMapping TOGGLE_INSTABREAK_KEY = new KeyMapping(
            "key.adaptionwheel.toggle_instabreak",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.adaptionwheel");

    public static final KeyMapping OPEN_CACHE_KEY = new KeyMapping(
            "key.adaptionwheel.open_cache",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.adaptionwheel");

    /**
     * The universal ability key. One slot means one key regardless of which ability is selected;
     * only the translation key changed from the old dive-specific binding, so the default stays R.
     */
    public static final KeyMapping ABILITY_KEY = new KeyMapping(
            "key.adaptionwheel.ability",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.adaptionwheel");

    private AdaptionKeybinds() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SCREEN_KEY);
        event.register(TOGGLE_INSTABREAK_KEY);
        event.register(OPEN_CACHE_KEY);
        event.register(ABILITY_KEY);
    }
}
