# Sword of Extermination: Three-Part Model Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (- [ ]) syntax for tracking.

**Goal:** Ship all three meshes from the updated SOE.blend as one game-ready assembly that sits exactly where the author fitted it to Cube.003, and record the mapping so it can be reproduced.

**Architecture:** One combined OBJ/bin (soe.obj -> soe.bin) holds blade + bandage + guard in shared Blender world coordinates, with per-mesh vertex colours as the material id. A small pure SwordFit helper turns the measured Cube.003 box into a scale/mirror/translation that maps Blender coordinates into the third-person arm frame; the renderer draws the single mesh with that one transform. GUI still uses the sprite; first-person and dropped contexts keep their roles with the new Z axis.

**Tech Stack:** Blender 5.3 headless (~/.local/share/Steam/steamapps/common/Blender/blender), Python stdlib (tools/gen_model_bin.py, tools/check_model_bins.py), Java 21 / NeoForge 21.1.248, FRRB v1 binary, NeoForge gametests.

**Spec:** The approved design in this conversation (2026-11-30): combined single bin, vertex-colour material ids, fit derived from Cube.003, scale ~0.1479 blocks/unit, no separate textures, no 26.3 port.

## Global Constraints

- Repo /home/alexquasar/Проекты/MCModsFin/adaptionwheel, branch 1.21.1; pull before work, commit each task, no assistant co-author trailer.
- Scratch files only under /mnt/Barracuda/tmp/opencode; never /tmp.
- The jar excludes **/*.obj; reload listeners read only assets/adaptionwheel/models/entity/soe.bin. Every OBJ change must be re-converted and python3 tools/check_model_bins.py must pass.
- FRRB v1 centre is applied by gen_model_bin.py, not at runtime; ObjMesh.parseBinary copies positions verbatim.
- Every gametest class needs @GameTestHolder(AdaptionWheel.MODID) and @PrefixGameTestTemplate(false), and every test method ends in helper.succeed().
- Verification: ./gradlew build --no-daemon, ./tools/validate-shaders.sh, ./tools/run-gametests.sh 4 150, ./tools/check-jar.sh, python3 tools/check_model_bins.py. Never run bare runGameTestServer unattended.

## Review Focus

- Three meshes must not drift apart: each bin is centred on its own bbox, so three separate exports would lose the author's fit. Pin with a single-bin OBJ containing all three objects and a test counting three distinct vertex colours.
- Blade length change: 9.056 source units at 0.1479 = 1.34 blocks, not the old 1.25. Pin the derived scale in SwordFitTests.
- Left/right mirroring: the author's blade sits on the -X side of Cube.003; right hand must mirror X, left must not. Pin both signs in SwordFitTests.
- Origin mismatch: the layer origin is 0.0625 sideways and 0.125 above the hand; missing those offsets puts the sword ~0.1 block off the arm. Pin absolute blade base/tip game coordinates in SwordFitTests.
- Silent centre loss: if parseBinary keeps discarding metadata centre, the renderer's fit is shifted by the whole assembly centre (~0.17, 0.03, -0.05 units). Pin ObjMesh.centre() against the shipped bin.

---

### Task 1: Export the three-mesh assembly

**Files:**
- Create: tools/export_soe.py
- Modify: src/main/resources/assets/adaptionwheel/models/entity/soe.obj
- Modify: src/main/resources/assets/adaptionwheel/models/entity/soe.bin (generated)

**Interfaces:**
- Consumes: ~/Blender/Ready/SOE.blend objects defaultMaterial.002 (blade), defaultMaterial.009 (bandage), defaultMaterial.131 (guard); Blender world matrices; each mesh's first UV layer.
- Produces: one OBJ with v x y z r g b lines (colours 0.72/0.78/0.88 blade, 0.95/0.88/0.72 bandage, 0.38/0.44/0.52 guard), shared world coordinates, no vn; regenerated soe.bin.

- [ ] **Step 1: Write the exporter**

tools/export_soe.py is a Blender --python script: read the output path after --; for each of the three named objects iterate mesh.loop_triangles, transform each vertex by object.matrix_world, write v, vt (first UV layer) and f lines; prefix each object's vertices with its tint. Do not write vn (the converter derives flat normals, as for the old sword). Fail loudly if an object or its UV layer is missing.

- [ ] **Step 2: Export and convert**

Run: ~/.local/share/Steam/steamapps/common/Blender/blender --background ~/Blender/Ready/SOE.blend --python tools/export_soe.py -- src/main/resources/assets/adaptionwheel/models/entity/soe.obj then python3 tools/gen_model_bin.py src/main/resources/assets/adaptionwheel/models/entity/soe.obj src/main/resources/assets/adaptionwheel/models/entity/soe.bin

Expected: OBJ has 1001 triangles (29 + 504 + 468) and three distinct 7-token v colours; bin is written without error.

- [ ] **Step 3: Verify the pair and commit**

Run: python3 tools/check_model_bins.py

Expected: 3/3 pass. Commit tools/export_soe.py and the regenerated soe.obj/soe.bin.

### Task 2: Expose FRRB centre from ObjMesh

**Files:**
- Modify: src/main/java/ru/adaptionwheel/client/ObjMesh.java
- Test: src/main/java/ru/adaptionwheel/test/ObjMeshTests.java

**Interfaces:**
- Consumes: FRRB metadata layer (Iffffff) centre fields, currently read as ignored ints.
- Produces: public Vector3f ObjMesh.centre() (read-only, in source units); constructor takes the centre on both parse paths.

- [ ] **Step 1: Write the failing test**

Add theSwordCarriesItsAssemblyCentre to ObjMeshTests: parse the shipped soe.bin, assert centre() is within 0.01 of (0.1666, 0.0337, -0.0486) and that corners[d+8..10] contains all three tints within 0.01. End with helper.succeed().

- [ ] **Step 2: Run it to verify it fails**

Run: ./tools/run-gametests.sh 4 150 filtered to ObjMeshTests (or the full suite). Expected: FAIL because centre() does not exist.

- [ ] **Step 3: Implement**

Add private final Vector3f centre to ObjMesh, pass (cx, cy, cz) from both parse() and parseBinary() (replace the three ignored getInt() reads with getFloat()), expose centre(). Keep positions verbatim - do not subtract the centre again.

- [ ] **Step 4: Run the test to verify it passes**

Run: same gametest command. Expected: PASS.

- [ ] **Step 5: Commit**

### Task 3: Add SwordFit and pin the arm mapping

**Files:**
- Create: src/main/java/ru/adaptionwheel/client/SwordFit.java
- Test: src/main/java/ru/adaptionwheel/test/SwordFitTests.java (new, with the two required class annotations)

**Interfaces:**
- Consumes: Cube.003 world bounds x[-0.74785,0.94016] y[-0.86646,0.82423] z[0.6589,5.73096].
- Produces: SwordFit.SCALE, SwordFit.sourceTranslation(boolean left), SwordFit.scale(boolean left), SwordFit.thirdPersonTranslation(boolean left, Vector3f centre), SwordFit.apply(Vector3f translation, Vector3f scale, Vector3f source).

- [ ] **Step 1: Write the failing tests**

SwordFitTests:
  - scaleFitsTheArmCube: SCALE within 1e-5 of 0.75 / (5.73096 - 0.6589).
  - bladeLandsOnTheRightArm: apply right-hand sourceTranslation(false)/scale(false) to the measured blade base (-0.93128, 0.02886, 4.14712) and tip (-0.93952, -0.01076, -4.90874); assert base x/y/z ~= 0.0894 / -0.1176 / 0.3907 and tip z ~= -0.9482, tolerance 0.002.
  - leftHandMirrorsX: same with left-hand transform; base x ~= -0.0894.
  - centreAdjustmentConsumesTheBinaryOffset: thirdPersonTranslation(false, C) plus scale(false) applied to source - C equals the right-hand source result, tolerance 1e-5.

- [ ] **Step 2: Run to verify failure** - new class does not exist.

- [ ] **Step 3: Implement SwordFit**

T = (left ? +0.0625 : -0.0625, -0.125, -0.125), A = (centre x of cube, centre y of cube, cube min z), M.x = left ? +1 : -1, M.y = M.z = 1. sourceTranslation = T - SCALE * M * A; scale = M * SCALE; thirdPersonTranslation = sourceTranslation + SCALE * M * centre. Values are source-space units; positions in the bin are source-minus-centre.

- [ ] **Step 4: Run to verify pass**, then commit.

### Task 4: Rewrite the renderer and document the fit

**Files:**
- Modify: src/main/java/ru/adaptionwheel/client/SwordOfExterminationRenderer.java
- Modify: AGENTS.md

**Interfaces:**
- Consumes: ObjMesh.centre(), SwordFit.*, the combined soe.bin.
- Produces: third-person draw of the whole assembly; first-person and dropped contexts adapted to the Z-axis mesh; documentation of the exact export and mapping.

- [ ] **Step 1: Rewrite the third-person transform**

Delete BLADE_LENGTH, ARM_SINK, ARM_RADIUS, ARM_TILT and the XP(90)/-height*0.5 logic. In THIRD_PERSON_*: pose.translate(SwordFit.thirdPersonTranslation(left, mesh.centre())), Vector3f s = SwordFit.scale(left); pose.scale(s.x, s.y, s.z), then draw. No extra centring translate.

- [ ] **Step 2: Adapt first-person and dropped contexts**

First person: keep sprite/scale intent but rotate the Z-axis assembly into view space and remove the old Y-base translate. Dropped/GROUND/FIXED/NONE: rotate XP(-90) so +Z (handle) points up, scale by 1 / 9.05586, lift by 0.5, and offset by -centre. GUI path stays untouched.

- [ ] **Step 3: Update javadoc and AGENTS.md**

Replace the old tip-at--Y / XP(90) / BLADE_LENGTH 1.25 sword bullet with: three meshes, one bin, Cube.003 bounds, 0.75-block arm, scale 0.1479, blade ~1.34, mirror for right hand, vertex-colour tints, and the exact export/convert commands. State that the sprite remains the GUI icon and that first-person is computed, not eyeballed.

- [ ] **Step 4: Verify and commit**

Run: ./gradlew build --no-daemon, ./tools/validate-shaders.sh, ./tools/run-gametests.sh 4 150, ./tools/check-jar.sh, python3 tools/check_model_bins.py. Expected: all pass; commit the renderer and docs.
