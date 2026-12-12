package ru.adaptionwheel.client.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import ru.adaptionwheel.AdaptionWheel;

/** A flat white (or black) silhouette render type, for a hit-flash: draw the model a second time
 *  with this type right after its normal pass, for 1-2 frames, same trick impact-frames uses for
 *  its invert overlay's texture override. */
public final class SilhouetteRenderType {

    public static RenderType white(Identifier texture) {
        return build("silhouette_white", texture);
    }

    public static RenderType black(Identifier texture) {
        return build("silhouette_black", texture);
    }

    private static RenderType build(String shaderName, Identifier texture) {
        // 26.4: simplified; silhouette uses entity cutout setup with mod shader.
        return RenderType.create("adaptionwheel_" + shaderName,
                RenderSetup.nonOitBuilder(com.mojang.blaze3d.pipeline.RenderPipeline.builder()
                                .withLocation(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "pipeline/" + shaderName))
                                .withVertexShader(Identifier.fromNamespaceAndPath("minecraft", "core/entity"))
                                .withFragmentShader(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "core/" + shaderName))
                                .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                                .withColorTargetState(new com.mojang.renderpearl.api.pipeline.ColorTargetState(BlendFunction.TRANSLUCENT))
                                .withCull(false)
                                .build())
                        .setOutline(RenderSetup.OutlineProperty.NONE)
                        .withTexture("Sampler0", texture)
                        .createRenderSetup());
    }

    private SilhouetteRenderType() {
    }
}