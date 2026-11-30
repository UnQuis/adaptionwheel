package ru.adaptionwheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * Impact-frame timing and camera punch for Dimension Destroy.
 *
 * <p>The two-tone panel was an immediate {@code ShaderInstance} fullscreen pass; 1.21.9 replaces
 * that with {@code RenderPipeline} and a submit-node collector. The server-side trigger, the
 * wall-clock pacing, the anime flash and the shake/FOV punch all still run here — only the stylised
 * panel itself is not drawn on 1.21.9.
 */
@EventBusSubscriber(modid = AdaptionWheel.MODID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class DimensionImpactFX {

    private static final float HOLD = 0.06f;
    private static final float FADE = 0.39f;
    private static final float FLASH_FADE = 0.12f;
    private static final float MAX_STEP = 1f / 20f;
    private static final float DETONATION_SECONDS = 0.05f;

    private static volatile float elapsed = Float.MAX_VALUE;
    private static volatile long lastFrameNanos;

    private DimensionImpactFX() {
    }

    public static void trigger() {
        elapsed = 0f;
        lastFrameNanos = 0L;
    }

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        elapsed += step();
        if (elapsed < HOLD + FADE || elapsed < FLASH_FADE) {
            renderFlash(event.getGuiGraphics());
        }
    }

    private static void renderFlash(GuiGraphics graphics) {
        if (!AdaptionConfig.DIMENSION_IMPACT_FLASH_ENABLED.get() || elapsed >= FLASH_FADE) {
            return;
        }
        float strength = AdaptionConfig.DIMENSION_IMPACT_FLASH_STRENGTH.get().floatValue();
        int frames = Math.max(1, AdaptionConfig.DIMENSION_IMPACT_FLASH_FRAMES.get());
        float durationMs = AdaptionConfig.DIMENSION_IMPACT_FLASH_MS.get().floatValue();
        int frame = Math.min(frames - 1, (int) (elapsed * 1000f / (durationMs / frames)));
        int alpha = (int) (Mth.clamp(strength, 0f, 1f) * 255f) << 24;
        int color = frame % 2 == 0 ? alpha | 0xFFFFFF : alpha | 0x000000;
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), color);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (elapsed >= HOLD + FADE || !AdaptionConfig.DIMENSION_IMPACT_FRAME_ENABLED.get()) {
            return;
        }
        float power = AdaptionConfig.DIMENSION_IMPACT_SHAKE_ENABLED.get()
                ? strengthAt(elapsed) * AdaptionConfig.DIMENSION_IMPACT_SHAKE_STRENGTH.get().floatValue()
                : 0f;
        if (power <= 0.01f) {
            return;
        }
        float t = elapsed * 47f;
        float yaw = event.getYaw() + (float) (Math.sin(t) + Math.sin(t * 2.17f) * 0.5f) * power;
        float pitch = event.getPitch() + (float) (Math.cos(t * 1.31f) + Math.sin(t * 2.83f) * 0.5f) * power;
        event.setRoll(event.getRoll() + (float) Math.sin(t * 0.87f) * power * 0.8f);
        if (elapsed < DETONATION_SECONDS) {
            pitch += (1f - elapsed / DETONATION_SECONDS) * power * 6f;
        }
        event.setYaw(yaw);
        event.setPitch(pitch);
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (elapsed >= HOLD + FADE || !AdaptionConfig.DIMENSION_IMPACT_FRAME_ENABLED.get()
                || !AdaptionConfig.DIMENSION_IMPACT_FOV_PUNCH_ENABLED.get()) {
            return;
        }
        float power = strengthAt(elapsed) * AdaptionConfig.DIMENSION_IMPACT_FOV_PUNCH_STRENGTH.get().floatValue();
        if (power > 0.001f) {
            event.setFOV((float) event.getFOV() * (1f - power));
        }
    }

    private static float strengthAt(float seconds) {
        if (seconds <= HOLD) {
            return 1f;
        }
        float fade = (seconds - HOLD) / FADE;
        if (fade >= 1f) {
            return 0f;
        }
        float remaining = 1f - fade;
        return remaining * remaining * remaining;
    }

    private static float step() {
        long now = System.nanoTime();
        long previous = lastFrameNanos;
        if (previous == 0L) {
            lastFrameNanos = now;
            return 0f;
        }
        float delta = (now - previous) / 1_000_000_000f;
        lastFrameNanos = now;
        return Math.min(delta, MAX_STEP);
    }
}
