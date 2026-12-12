package ru.adaptionwheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * Screen grade while the wearer stands inside a Time Warp zone (26.4 port).
 *
 * <p>26.4 uses RenderHudEvent and the GUI extractor's simple 5-arg fill; the 1.21.1
 * multiply+glow RenderType blend is approximated with a translucent icy overlay.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class TimeWarpFilter {

    private static final int TINT_R = 80;
    private static final int TINT_G = 150;
    private static final int TINT_B = 220;
    private static final int MAX_ALPHA = 70;

    /** Fast in, slow out: the tint lands with the zone and lingers after it ends. */
    private static final float RISE = 0.25f;
    private static final float FALL = 0.06f;

    private static float intensity;
    private static float previousIntensity;

    private TimeWarpFilter() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        previousIntensity = intensity;
        // The grade belongs to the slowed world, not to the caster: it comes on when the player
        // steps into the zone and leaves with them.
        float target = TimeWarpClient.dentro(Minecraft.getInstance().player) ? 1f : 0f;
        intensity += (target - intensity) * (target > intensity ? RISE : FALL);
        if (intensity < 0.002f) {
            intensity = 0f;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderHudEvent.Pre event) {
        if (!AdaptionConfig.TIME_WARP_FILTER.get()) {
            return;
        }
        float frame = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float t = Mth.lerp(frame, previousIntensity, intensity);
        if (t <= 0.002f) {
            return;
        }
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int alpha = Math.clamp(Math.round(MAX_ALPHA * t), 0, 255);
        int color = (alpha << 24) | (TINT_R << 16) | (TINT_G << 8) | TINT_B;
        graphics.fill(0, 0, width, height, color);
    }
}
