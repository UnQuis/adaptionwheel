package ru.adaptionwheel.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import org.joml.Matrix4f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Compatibility shim for the 1.21.1 {@code ShaderInstance} immediate-draw API.
 *
 * <p>1.21.5 replaced {@code ShaderInstance} with immutable {@link RenderPipeline}s and per-pass
 * uniform uploads. The mod's three shader effects still use the old call shape, so this shim
 * parses the existing shader JSON (uniform names, samplers) into a pipeline and buffers uniform
 * writes until the accompanying {@code BufferUploader.draw} issues one RenderPass.
 */
public final class ShaderInstance {
    private static ShaderInstance current;

    private final RenderPipeline pipeline;
    private final VertexFormat.Mode mode;
    private final Map<String, float[]> floats = new HashMap<>();
    private final Map<String, Matrix4f> matrices = new HashMap<>();
    private final Map<String, GpuTexture> samplers = new HashMap<>();
    private RenderTarget target;

    public ShaderInstance(ResourceLocation id, VertexFormat format, VertexFormat.Mode mode,
                          boolean cull, boolean depthWrite, boolean depthTest, boolean blend) {
        this.mode = mode;
        String path = "assets/" + id.getNamespace() + "/shaders/core/" + id.getPath() + ".json";
        JsonObject json;
        try (InputStream in = ShaderInstance.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing shader definition " + path);
            json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException("Could not read shader definition " + path, e);
        }
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(id)
                .withVertexShader(shaderRef(json.get("vertex").getAsString()))
                .withFragmentShader(shaderRef(json.get("fragment").getAsString()))
                .withVertexFormat(format, mode)
                .withCull(cull)
                .withDepthWrite(depthWrite)
                .withDepthTestFunction(depthTest ? DepthTestFunction.LEQUAL_DEPTH_TEST : DepthTestFunction.NO_DEPTH_TEST)
                .withoutBlend();
        if (blend) builder.withBlend(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT);
        JsonArray samplersJson = json.getAsJsonArray("samplers");
        if (samplersJson != null) for (JsonElement e : samplersJson) {
            String name = e.isJsonObject() ? e.getAsJsonObject().get("name").getAsString() : e.getAsString();
            builder.withSampler(name);
        }
        JsonArray uniforms = json.getAsJsonArray("uniforms");
        if (uniforms != null) for (JsonElement e : uniforms) {
            JsonObject u = e.getAsJsonObject();
            String name = u.get("name").getAsString();
            String type = u.get("type").getAsString();
            int count = u.get("count").getAsInt();
            UniformType ut = switch (type) {
                case "matrix4x4" -> UniformType.MATRIX4X4;
                case "int" -> switch (count) { case 3 -> UniformType.IVEC3; default -> UniformType.INT; };
                default -> switch (count) { case 1 -> UniformType.FLOAT; case 2 -> UniformType.VEC2; case 3 -> UniformType.VEC3; default -> UniformType.VEC4; };
            };
            builder.withUniform(name, ut);
            float[] values = new float[ut.count()];
            JsonArray initial = u.getAsJsonArray("values");
            if (initial != null) for (int i = 0; i < Math.min(values.length, initial.size()); i++) {
                values[i] = initial.get(i).getAsFloat();
            }
            floats.put(name, values);
        }
        this.pipeline = builder.build();
    }

    public static ShaderInstance current() { return current; }

    public RenderPipeline pipeline() { return pipeline; }

    public void setTarget(RenderTarget target) { this.target = target; }

    public Uniform safeGetUniform(String name) {
        return new Uniform(name);
    }

    public void setSampler(String name, GpuTexture texture) { samplers.put(name, texture); }

    private static ResourceLocation shaderRef(String raw) {
        ResourceLocation r = ResourceLocation.parse(raw);
        String path = r.getPath();
        if (path.startsWith("core/")) return r;
        return ResourceLocation.fromNamespaceAndPath(r.getNamespace(), "core/" + path);
    }

    public void apply() { current = this; }

    public void clear() { if (current == this) current = null; }

    public final class Uniform {
        private final String name;
        private Uniform(String name) { this.name = name; }
        public void set(float... values) { floats.put(name, values.clone()); }
        public void set(Matrix4f matrix) { matrices.put(name, new Matrix4f(matrix)); }
        public void set(int value) { floats.put(name, new float[]{value}); }
    }

    /** Issues one immediate draw with this shader's buffered uniforms. */
    public void draw(MeshData mesh) {
        RenderTarget rt = target != null ? target : Minecraft.getInstance().getMainRenderTarget();
        GpuTexture color = rt.getColorTexture();
        GpuTexture depth = rt.useDepth ? rt.getDepthTexture() : null;
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
            pass.setPipeline(pipeline);
            var vb = pipeline.getVertexFormat().uploadImmediateVertexBuffer(mesh.vertexBuffer());
            pass.setVertexBuffer(0, vb);
            var seq = RenderSystem.getSequentialBuffer(mode);
            var ib = mesh.indexBuffer() == null
                    ? seq.getBuffer(mesh.drawState().indexCount())
                    : pipeline.getVertexFormat().uploadImmediateIndexBuffer(mesh.indexBuffer());
            pass.setIndexBuffer(ib, mesh.indexBuffer() == null ? seq.type() : mesh.drawState().indexType());
            for (Map.Entry<String, GpuTexture> e : samplers.entrySet()) pass.bindSampler(e.getKey(), e.getValue());
            Set<String> uploaded = new HashSet<>();
            for (Map.Entry<String, float[]> e : floats.entrySet()) pass.setUniform(e.getKey(), e.getValue());
            for (Map.Entry<String, Matrix4f> e : matrices.entrySet()) { pass.setUniform(e.getKey(), e.getValue()); uploaded.add(e.getKey()); }
            if (pipeline.getUniforms().stream().anyMatch(u -> u.name().equals("GameTime")) && !uploaded.contains("GameTime")) {
                pass.setUniform("GameTime", RenderSystem.getShaderGameTime());
            }
            pass.drawIndexed(0, mesh.drawState().indexCount());
        } finally {
            mesh.close();
        }
    }
}
