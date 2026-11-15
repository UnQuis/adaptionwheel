package ru.adaptionwheel.client.render.pipeline;

/*
 * PROTOTYPE (26.3 adaptation sketch): add wheel_metal pipeline alongside SLASH/DIMENSION_IMPACT.
 * Follows the existing 26.3 RenderPipeline/BindGroupLayout style used in ModRenderPipelines.
 *
 * Open issues to resolve against real 26.3 APIs:
 * - Exact shader JSON/interface expected by 26.3 pipelines (current wheel_metal.json is 1.21.1
 *   ShaderInstance schema with attributes/samplers/uniforms arrays).
 * - How to supply a large custom uniform set per draw: either a dedicated uniform buffer block
 *   (preferred, like DimensionImpactUniforms) or multiple bind-group entries. 1.21.1 flattened
 *   8 light sources into 16 vec4 uniforms due ShaderInstance count limits.
 * - Vertex format/binding: POSITION_TEX_COLOR_NORMAL for mesh geometry.
 * - Whether globals/projection/dynamic-transforms/fog bind groups are needed or a fully custom
 *   bind layout is simpler (wheel shader computes projection from explicit matrix + camera).
 * - Depth compare must be GREATER_THAN_OR_EQUAL on 26.3 reversed-Z world pass.
 */

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import ru.adaptionwheel.AdaptionWheel;

@EventBusSubscriber(modid = AdaptionWheel.MODID, value = Dist.CLIENT)
public final class ModRenderPipelinesWheelMetalPrototype {

    // Example custom layout shape (actual contents must match shader/uniform-buffer packing):
    // - uniform buffer: WheelProj(mat4), WheelCamera(vec3+pad), WheelCentre(vec3+pad),
    //   WheelSun(vec4), WheelSunCol(vec4), WheelSky(vec4), WheelParams(vec4), WheelGround(vec4),
    //   WheelGlow(vec4/float), WheelLightPos0..7(vec4), WheelLightCol0..7(vec4)
    // - sampler: Sampler0 (dharma_chakra texture)
    private static final BindGroupLayout WHEEL_METAL_BINDINGS = BindGroupLayout.builder()
            .withUniform("WheelUniforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Sampler0", UniformType.COMBINED_IMAGE_SAMPLER)
            .build();

    public static final RenderPipeline WHEEL_METAL = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "pipeline/wheel_metal"))
            .withVertexShader(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "core/wheel_metal"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(AdaptionWheel.MODID, "core/wheel_metal"))
            .withBindGroupLayout(WHEEL_METAL_BINDINGS)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            // Metal is opaque-ish cutout in practice; keep blending off unless alpha needed.
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
            .withCull(false)
            .build();

    private ModRenderPipelinesWheelMetalPrototype() {
    }

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(WHEEL_METAL);
    }
}
