package ru.adaptionwheel.compat;

import com.mojang.blaze3d.vertex.MeshData;

/** 1.21.5 removed this helper; the mod's immediate draws go through its shader compatibility layer. */
public final class BufferUploader {
    private BufferUploader() {}
    public static void draw(MeshData mesh) {
        ShaderInstance active = ShaderInstance.current();
        if (active == null) throw new IllegalStateException("No shader bound for BufferUploader.draw");
        active.draw(mesh);
    }
}
