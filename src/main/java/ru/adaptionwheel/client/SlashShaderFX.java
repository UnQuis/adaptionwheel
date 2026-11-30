package ru.adaptionwheel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

/**
 * 1.21.9 replaced {@code ShaderInstance} and immediate {@code BufferUploader} draws with
 * {@code RenderPipeline} + {@code SubmitNodeCollector}. The slash's gameplay (spawn, travel,
 * pierce, damage) is unchanged; only the custom GPU blade is not drawn on this version.
 */
public final class SlashShaderFX {

    private SlashShaderFX() {
    }

    public static boolean ready() {
        return false;
    }

    public static void draw(PoseStack poseStack, float length, float curveAmount,
                            float glowHalf, float coreHalf, float taperPower,
                            int[] tint, float alpha, int[] glow, float glowAlpha,
                            Matrix4f viewProjection, boolean depthTest,
                            float age, int seed) {
        // No immediate shader draw in 1.21.9.
    }
}
