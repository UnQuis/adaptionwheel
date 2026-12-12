package ru.adaptionwheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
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

    /** How much each channel darkens at full intensity. Blue is nearly untouched: it is the hue. */
    private static final float DIM_R = 0.45f;
    private static final float DIM_G = 0.18f;
    private static final float DIM_B = 0.04f;
    /** Additive haze at full intensity, out of 255. */
    private static final int GLOW_R = 6;
    private static final int GLOW_G = 26;
    private static final int GLOW_B = 38;

    /** Fast in, slow out: the grade lands with the zone and lingers after it ends. */
    private static final float RISE = 0.25f;
    private static final float FALL = 0.06f;

    /** Multiply the frame by the vertex colour. */
    private static final RenderType MULTIPLY = new Tint("adaptionwheel_time_warp_multiply",
            () -> {
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                RenderSystem.enableBlend();
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR,
                        GlStateManager.DestFactor.ZERO, GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO);
                RenderSystem.disableDepthTest();
                RenderSystem.depthMask(false);
                RenderSystem.disableCull();
            },
            () -> {
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                RenderSystem.enableDepthTest();
                RenderSystem.enableCull();
            });

    /** Add the vertex colour to the frame. */
    private static final RenderType GLOW = new Tint("adaptionwheel_time_warp_glow",
            () -> {
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                RenderSystem.enableBlend();
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO);
                RenderSystem.disableDepthTest();
                RenderSystem.depthMask(false);
                RenderSystem.disableCull();
            },
            () -> {
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
                RenderSystem.depthMask(true);
                RenderSystem.enableDepthTest();
                RenderSystem.enableCull();
            });

    private static float intensity;
    private static float previousIntensity;

    private TimeWarpFilter() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
        float frame = event.getPartialTick();
        float t = previousIntensity + (intensity - previousIntensity) * frame;
        if (t <= 0.002f) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int glow = glow(t);
        graphics.fill(MULTIPLY, 0, 0, width, height, multiply(t));
        if ((glow & 0xFFFFFF) != 0) {
            graphics.fill(GLOW, 0, 0, width, height, glow);
        }
        // Flushed here, before the HUD is drawn: the grade belongs under it, and the buffer
        // source would otherwise flush these batches at the end of the frame, on top.
        graphics.flush();
    }

    private static int multiply(float t) {
        return 0xFF000000
                | channel(1f - DIM_R * t) << 16
                | channel(1f - DIM_G * t) << 8
                | channel(1f - DIM_B * t);
    }

    private static int glow(float t) {
        return 0xFF000000
                | channel(GLOW_R * t) << 16
                | channel(GLOW_G * t) << 8
                | channel(GLOW_B * t);
    }

    private static int channel(float value) {
        int scaled = Math.round(value * 255f);
        return Math.max(0, Math.min(255, scaled));
    }

    /** A flat coloured quad whose own setup supplies the shader and the blend. */
    private static final class Tint extends RenderType {
        Tint(String name, Runnable setup, Runnable clear) {
            super(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256,
                    false, false, setup, clear);
        }
    }
}
