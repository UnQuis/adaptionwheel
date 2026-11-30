#!/usr/bin/env python3
"""Export the three Sword of Extermination meshes as one OBJ assembly.

Run with Blender, not plain Python:

  blender --background ~/Blender/Ready/SOE.blend --python tools/export_soe.py -- OUTPUT.obj

All three objects are written in their shared world coordinates so the fit to
Cube.003 survives the round trip. Each object's vertices carry a flat colour as
the OBJ vertex-colour extension (v x y z r g b): tools/gen_model_bin.py stores
it in data4.x / packed RGBA and the renderer uses it as the material id.
"""

import sys
from pathlib import Path

import bpy

PARTS = (
    ("defaultMaterial.002", (0.72, 0.78, 0.88)),  # blade: steel
    ("defaultMaterial.009", (0.95, 0.88, 0.72)),  # bandage: cream leather
    ("defaultMaterial.131", (0.38, 0.44, 0.52)),  # guard: dark metal
)


def main():
    if "--" not in sys.argv:
        raise SystemExit("usage: blender --background SOE.blend --python export_soe.py -- OUTPUT.obj")
    output = Path(sys.argv[sys.argv.index("--") + 1]).resolve()

    lines = ["# Sword of Extermination: blade + bandage + guard, fitted to Cube.003"]
    vertex_base = 1
    uv_base = 1
    total_triangles = 0

    for name, colour in PARTS:
        obj = bpy.data.objects.get(name)
        if obj is None or obj.type != "MESH":
            raise SystemExit("missing mesh object: " + name)
        mesh = obj.data
        uv = mesh.uv_layers.active
        if uv is None:
            raise SystemExit("mesh has no active UV layer: " + name)

        for vertex in mesh.vertices:
            x, y, z = obj.matrix_world @ vertex.co
            lines.append("v %.6f %.6f %.6f %.4f %.4f %.4f" % (x, y, z, *colour))
        for loop in mesh.loops:
            u, v = uv.data[loop.index].uv
            lines.append("vt %.6f %.6f" % (u, v))

        for tri in mesh.loop_triangles:
            indices = []
            for loop_index in tri.loops:
                vi = vertex_base + mesh.loops[loop_index].vertex_index
                vti = uv_base + loop_index
                indices.append("%d/%d" % (vi, vti))
            lines.append("f " + " ".join(indices))
            total_triangles += 1

        vertex_base += len(mesh.vertices)
        uv_base += len(mesh.loops)

    if total_triangles == 0:
        raise SystemExit("no triangles exported")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("exported %d triangles from %d meshes to %s" % (total_triangles, len(PARTS), output))


if __name__ == "__main__":
    main()
