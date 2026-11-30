package ru.adaptionwheel.compat1218;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 1.21.8 removed ShaderInstance in favour of RenderPipeline; the mod keeps its shader code and
 * timing behind this shim so it compiles unchanged. Draws are no-ops until the pipelines are ported.
 */
public class ShaderInstance {
    public ShaderInstance(ResourceProvider provider, ResourceLocation location, VertexFormat format) throws java.io.IOException {
    }

    public static final class Uniform {
        public void set(Matrix4f value) {}
        public void set(float value) {}
        public void set(float x, float y) {}
        public void set(float x, float y, float z) {}
        public void set(float x, float y, float z, float w) {}
        public void set(int value) {}
        public void set(Vector3f value) {}
        public void set(double x, double y, double z) {}
    }

    public Uniform safeGetUniform(String name) {
        return new Uniform();
    }

    public void setSampler(String name, int value) {}
    public void apply() {}
    public void clear() {}
}
