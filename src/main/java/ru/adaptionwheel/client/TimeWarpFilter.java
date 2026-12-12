package ru.adaptionwheel.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import ru.adaptionwheel.AdaptionWheel;
import ru.adaptionwheel.config.AdaptionConfig;

/**
 * The screen grade while the wearer's own Time Warp zone runs, adapted from the Sandevistan
 * implementation: the finished frame is multiplied by an icy tint and then lifted with a pale
 * cyan glow.
 *
 * <p>It hangs off {@code RenderGuiEvent.Pre} rather than a world stage on purpose. By then the
 * world, the particles and the first-person hand are all in the framebuffer and the HUD is not,
 * so one multiply covers exactly the scene and leaves the HUD readable on top -- the same lesson
 * as the Dimension Destroy impact frame.
 *
 * <p>Both passes are ordinary {@link RenderType}s drawn through {@link GuiGraphics}, not an
 * immediate {@code BufferUploader} draw: the render type owns the blend state and the shader, so
 * the draw goes through the same path as every HUD element instead of depending on whatever
 * state the previous stage happened to leave behind.
 *
 * <p>The palette is the Time Warp afterimage tint ({@code 0.49, 0.83, 1.0}) pushed into a grade:
 * red is what drops in the multiply, which is what turns a warm scene cold.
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

    /** Fast in, slow out: the tint lands with the zone and lingers after it ends. */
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
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        if (!AdaptionConfig.TIME_WARP_FILTER.get()) {
            return;
        }
        float t = Mth.lerp(event.getPartialTick().getGameTimeDeltaPartialTick(false),
                previousIntensity, intensity);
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
                | Math.round(GLOW_R * t) << 16
                | Math.round(GLOW_G * t) << 8
                | Math.round(GLOW_B * t);
    }

    private static int channel(float value) {
        return Mth.clamp(Math.round(value * 255f), 0, 255);
    }

    /** A flat coloured quad whose own setup supplies the shader and the blend. */
    private static final class Tint extends RenderType {
        Tint(String name, Runnable setup, Runnable clear) {
            super(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256,
                    false, false, setup, clear);
        }
    }
}
