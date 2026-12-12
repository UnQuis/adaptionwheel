package ru.adaptionwheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * The screen grade while the player stands inside a running Time Warp zone, adapted from the
 * Sandevistan implementation: the finished frame is tinted icy and lifted with a pale cyan glow.
 *
 * <p>It hangs off {@code RenderGuiEvent.Pre} rather than a world stage on purpose. By then the
 * world, the particles and the first-person hand are all in the framebuffer and the HUD is not,
 * so one pass covers exactly the scene and leaves the HUD readable on top -- the same lesson as
 * the Dimension Destroy impact frame.
 *
 * <p>The gate is the player's position, not the caster's identity: the grade comes on when the
 * player steps into the zone and leaves with them, whether the zone is theirs or someone else's.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class TimeWarpFilter {

    /** Fast in, slow out: the grade lands with the zone and lingers after it ends. */
    private static final float RISE = 0.25f;
    private static final float FALL = 0.06f;

    private static float intensity;
    private static float previousIntensity;

    private TimeWarpFilter() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ramp();
    }

    private static void ramp() {
        previousIntensity = intensity;
        float target = TimeWarpClient.dentro(Minecraft.getInstance().player) ? 1f : 0f;
        intensity += (target - intensity) * (target > intensity ? RISE : FALL);
        if (intensity < 0.002f) {
            intensity = 0f;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        if (!AdaptionConfig.TIME_WARP_FILTER.get()) {
            return;
        }
        float frame = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float t = previousIntensity + (intensity - previousIntensity) * frame;
        if (t <= 0.002f) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        // 1.21.5 moved shader programs behind RenderPipeline and dropped RenderSystem.setShader,
        // so the true multiply is not available here. A plain alpha fill with a dark cyan reads as
        // the same cold grade; it is a wash rather than a multiply.
        graphics.fill(0, 0, width, height, wash(t));
        int glow = glow(t);
        if ((glow >>> 24) != 0) {
            graphics.fill(0, 0, width, height, glow);
        }
    }

    /** Alpha-blended cold wash: warm channels drop, blue is lifted. */
    private static int wash(float t) {
        return channel(0.45f * t) << 24
                | channel(0.10f) << 16
                | channel(0.42f) << 8
                | channel(0.52f);
    }

    private static int glow(float t) {
        return channel(0.12f * t) << 24
                | channel(0.78f) << 16
                | channel(0.91f) << 8
                | channel(1.00f);
    }

    private static int channel(float value) {
        int scaled = Math.round(value * 255f);
        return Math.max(0, Math.min(255, scaled));
    }
}
