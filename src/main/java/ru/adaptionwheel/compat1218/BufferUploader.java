package ru.adaptionwheel.compat1218;

import com.mojang.blaze3d.vertex.MeshData;

/** 1.21.8 replaced immediate uploads with RenderPass; kept so the mod's draw code still compiles. */
public final class BufferUploader {
    private BufferUploader() {}

    public static void draw(MeshData mesh) {}
    public static void drawWithShader(MeshData mesh) {}
}
