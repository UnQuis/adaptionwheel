package ru.adaptionwheel.compat;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

/** Bridges the 1.20.5+ Tesselator.begin()/buildOrThrow() API to 1.20.2. */
public final class RenderCompat {
    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(mode, format);
        return builder;
    }

    private RenderCompat() { }
}
