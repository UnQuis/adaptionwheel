# Wheel metal runtime path: 1.21.1 -> 26.3 adaptation plan (wheel-metal)

## Scope and sources inspected

- **1.21.1 source of truth (this worktree / `1.21.1` HEAD):** `client/WheelRenderer`, `client/ObjMesh`, `client/WheelLights`, `client/DharmaChakraModel`, shaders `assets/adaptionwheel/shaders/core/wheel_metal.{vsh,fsh,json}`, reload/registration in `WheelRenderer` (`RegisterClientReloadListenersEvent`, `RegisterShadersEvent`), config `visual.wheelMetalShader`, AGENTS.md metal/shader notes.
- **26.3 integration/reference:** `port/26.3-sync @ f90052b`, render followup worktree `/mnt/Barracuda/tmp/opencode/adaptionwheel-26.3-render-followup` (simplified baked wheel), render-port commit `4a00b3f` (ported render/FX pipeline + added wheel_metal shader assets and updated shader uniforms for sun disc; replaced 1.21.1 WheelRenderer with 26.3 baked `AvatarRenderState`/`SubmitNodeCollector` renderer).
- **26.3 render architecture patterns:** `client/render/pipeline/ModRenderPipelines` (`RegisterRenderPipelinesEvent`, `RenderPipeline` builder, `BindGroupLayout`, `Identifier`, reversed-Z `CompareOp.GREATER_THAN_OR_EQUAL`), `client/render/ModRenderTypes` (`RenderType.create` + `RenderSetup`), slash path (`FlyingSlashRenderer`/`SlashBladeMesh`/`CursedSlashRenderer` submit via `collector.submitCustomGeometry(..., ModRenderTypes.slash(), ...)`), impact frame uses custom pipeline + `RenderGuiEvent`/immediate screen-quad style submission, `WheelRenderer` uses `AvatarRenderStateModifier` + `RenderLivingEvent.Post<?,?,?>` and `collector.submitModelPart(...)` with `RenderTypes.entityCutout(...)`.

## Current 26.3 state (base/followup)

- Wheel rendered as **baked `DharmaChakraModel` ModelPart** submitted through `SubmitNodeCollector.submitModelPart` in `RenderLivingEvent.Post` using `AvatarRenderState` render-data (`WEARING_WHEEL`, `ADAPT_COUNT`, `WORLD_TIME`).
- **No runtime wheel_metal path:** no `ObjMesh`, no `WheelLights`, no `wheel_metal` pipeline/render type, no mesh reload listener, no shader uniform upload/draw code. Lighting is `FULL_BRIGHT` cutout tint (no world lightmap sampling, no PBR/env reflections, no local light blobs, no darkness glow logic in renderer). Continuous spin animation (`SPIN_RADS_PER_TICK`) differs from 1.21.1 detent/spoke-click behavior.
- `4a00b3f` brought in updated `wheel_metal.{json,vsh,fsh}` assets (sun as world-position+radius disc via `WheelSun vec4`/`WheelSunCol`) but **not** the Java runtime or pipeline registration for them.

## 1.21.1 wheel_metal runtime (what must be preserved conceptually)

1. **Geometry/loading:** `ObjMesh` parses OBJ (`v/vt/vn/f`, vertex colors, centering, radius/height, triangle soup + `quadCorners()` degenerate-quad repack for QUADS consumers), loaded via resource reload listener (`SimplePreparableReloadListener`) off render thread; fallback to `DharmaChakraModel` ModelPart when missing/failed.
2. **Per-frame state/animation:** per-player spoke-click `SpinState` (ease-out-back, max animated steps snap), bob, smooth growth/tint from adapt count, world-space pose (no body-yaw follow), real block/sky light sampled at wheel block (`LightLayer`/`LightTexture.pack`), darkness glow derived from `ClientAdaption.active(ENV_DARKNESS)` (local) or worn wheel component (remote).
3. **Two render paths, shader-first:**
   - **Shader path (preferred):** custom `ShaderInstance` (`wheel_metal`, `POSITION_TEX_COLOR_NORMAL`), immediate draw (`Tesselator` TRIANGLES + `BufferUploader.draw`) because per-wheel uniforms (eye/camera, centre, sun pos+radius/color, sky/params/ground/glow, 8x light pos/col) cannot be batched in one `RenderType`; sets view-projection as `projection*modelView`, subtracts camera in vertex shader, uploads many scalar/vec uniforms (arrays flattened to `WheelLightPos0..7`/`WheelLightCol0..7` due `Uniform.uploadAsFloat` count limits), binds texture sampler, builds world-space vertices with transformed normals.
   - **CPU-lit fallback path:** OBJ drawn through `MultiBufferSource`/`RenderType.entityCutoutNoCull` with per-vertex Blinn-Phong+rim baked into vertex colors using world light/view/sun in mesh-local-rotated frame; preserves vanilla lightmap/overlay inputs.
   - **Model fallback:** baked 25-cube `DharmaChakraModel` if OBJ unavailable.
4. **Environment/reflections:** analytic sky/sun-moon disc in shader, local emissive block lights from `WheelLights` (radius 8, cached, ranked, occlusion raycast, warm/default color table) reflected as moving blobs/images; sky visibility gated by sky light layer (not combined brightness).
5. **Config/robustness:** `visual.wheelMetalShader` toggle (client), one-shot warnings, logout/cache clears, avoids per-frame allocations via scratch vectors, culling/depth/blend state managed for immediate draw.

## 26.3 architecture implications / API gaps

| Area | 1.21.1 | 26.3 (reference/followup) | Gap / adaptation |
|---|---|---|---|
| Identifiers | `ResourceLocation` | `Identifier` | Mechanical rename (`fromNamespaceAndPath` exists similarly). |
| Entity render hook | `RenderLivingEvent.Post<?,?>` gives entity+PoseStack+MultiBufferSource+partialTick | `RenderLivingEvent.Post<?,?,?>` gives `LivingEntityRenderState` + PoseStack + `SubmitNodeCollector`; entity/player resolved via render state/modifier context | Must move per-player data into `AvatarRenderState` via `AvatarRenderStateModifier` (wearing, adaptCount, world time/age, maybe light/glow inputs) or otherwise derive safely; no direct `entity` in submit path. |
| Submission | `VertexConsumer`/buffers, `BufferUploader`, `RenderSystem` state, `ShaderInstance`+`safeGetUniform` | Collector/submit-node graph (`submitModelPart`, `submitCustomGeometry`), `RenderPipeline`+`RenderType`/`RenderSetup`, bind groups/uniform buffers in renderpearl; reversed-Z depth compare | **Largest gap:** 1.21.1 shader path is imperative immediate GL-style draw with ad-hoc uniforms and state toggles. 26.3 expects pipeline-driven submission; custom geometry can be submitted (`slash` pattern) but per-draw uniform variability and non-standard bind layouts need a 26.3-specific mechanism (uniform buffer struct / custom bind group or renderer pass) analogous to `DimensionImpactRenderer`/`SlashBladeMesh` usage, not `ShaderInstance.safeGetUniform`. |
| Shader registration/loading | `RegisterShadersEvent` + `new ShaderInstance(provider, id, format)` | `RegisterRenderPipelinesEvent` registering `RenderPipeline` objects (vertex/fragment, bind group layouts, vertex bindings, blend/depth/cull) | wheel_metal needs a **RenderPipeline** (and likely `RenderType`/`RenderSetup`) instead of `ShaderInstance`. Shader JSON/uniform declarations may need 26.3 form to match bind-group/uniform-buffer expectations (current assets are 1.21.1-style `attributes/samplers/uniforms` schema). |
| Reload listener | `RegisterClientReloadListenersEvent` + `SimplePreparableReloadListener` | 26.3 resource reload API differs (check `PreparableReloadListener`/client reload registration events in 26.3) | `ObjMesh` load is portable; wiring must be reimplemented for 26.3. |
| ModelPart render | `ModelPart.render(pose, consumer, light, overlay, argb)` | `collector.submitModelPart(part, pose, renderType, lightCoords, overlay, outline, argb)` (`LightCoordsUtil.FULL_BRIGHT` etc.) | Fallback/baked path already mapped in followup. |
| Lighting inputs | `entity.level().getBrightness(LightLayer.*)` + `LightTexture.pack`, `getLightLevelDependentMagicValue` pitfalls noted | Render state carries packed light in many cases; for custom analytic shading we still need block/sky amounts and world position — can sample from client level/entity context captured in modifier if available, or accept approximation | Need a safe way to obtain level/time/camera/sun/light context for custom draw under submit flow. |
| Curios/slot lookup | Direct Curios in 1.21.1 code paths shown | 26.3 uses `WheelSlots` compat abstraction (optional/reflective Curios) in followup | Port must use `WheelSlots` and avoid hard Curios coupling in common 26.3 paths. |
| Config | `AdaptionConfig.WHEEL_SHADER_ENABLED` (1.21.1) | Config surface may differ on 26.3 port tree | Gate must follow 26.3 config API/names if present; fallback should default to baked/safe path. |

## Files to port/adapt (by role)

**Directly portable logic (mostly mechanical API swaps):**
- `client/ObjMesh.java` — pure parser/math, no MC render API except usage style; rename identifiers only if needed, keep quad repack/STRIDE contract.
- `client/WheelLights.java` — world queries (`ClientLevel`, `BlockPos`, clip, registries) mostly stable; verify 26.3 class/method names (`getLightEmission`, clip context enums, `level.getGameTime`/brightness access).
- wheel pose/animation math extracted from `WheelRenderer` (spin state, growth/tint, bob, scale by mesh radius vs model pixels) — reusable across paths.

**Must be rewritten for 26.3 render system:**
- `client/WheelRenderer.java` — split into (a) render-state population/modifier compatible with `AvatarRenderState`, (b) baked fallback submit path (current 26.3 behavior, keep working), (c) optional custom OBJ/shader submit path behind capability/config check.
- Shader integration: new `client/render/pipeline/WheelMetalPipeline` (or extend `ModRenderPipelines`) + `client/render/ModRenderTypes` entry for wheel metal; uniform/bind-group plumbing appropriate to 26.3 (likely a small uniform buffer record/encoder like `DimensionImpactUniforms` pattern) instead of `ShaderInstance` field + `safeGetUniform` calls.
- Shader assets: adapt `wheel_metal.json` (and possibly vsh/fsh interface) from 1.21.1 `ShaderInstance` schema to 26.3 pipeline/shader expectations; `4a00b3f` already evolved sun uniforms to vec4 disc form — reconcile with chosen 26.3 binding model.
- Reload registration: 26.3-compatible OBJ reload hook and client cache reset hooks (`ClientPlayerNetworkEvent.LoggingOut` equivalent).

**Keep as fallbacks / references:**
- `client/DharmaChakraModel` baked model path — required fallback and lowest-risk render mode.
- 1.21.1 CPU-lit OBJ path — valuable as intermediate fallback if shader pipeline path blocked; may be implementable via `submitCustomGeometry` + entity-cutout render type if vertex-color/lighting semantics can be matched under 26.3.

## Risks and unknowns

- **Primary blocker:** 26.3 custom shader uniform submission for a highly parameterized per-entity draw (16+ light uniforms + matrices/colors/flags) is not demonstrated by existing slash/impact code in followup; may require renderpearl bind-group/uniform-buffer support details not present in this checkout.
- **Reversed-Z / depth state:** custom pipelines in 26.3 use `CompareOp.GREATER_THAN_OR_EQUAL` (see `SLASH`) — wheel metal must match world depth semantics.
- **Matrix conventions:** 1.21.1 relied on `RenderSystem.getProjectionMatrix/getModelViewMatrix` and camera-relative pose behavior; 26.3 submit/custom-geometry provides different transform inputs — easy to get invisible geometry (same silent failure class documented in AGENTS).
- **Shader asset format drift:** 1.21.1 `wheel_metal.json` `uniforms`/`attributes` layout likely incompatible with 26.3 pipeline; needs validation against 26.3 loader expectations.
- **Render-state data availability:** camera, sun angle, sky color, precise light sampling, and local-player-only adaptation flags must be sourced correctly in modifier/extract phases without entity leaks across frames.
- **No in-tree 26.3 wheel runtime to compile against here:** this worktree is 1.21.1, so a true 26.3 build verification cannot be completed locally in-place.

## Minimal prototype/fallback strategy (feasible without breaking baked rendering)

1. **Preserve baked `submitModelPart` path as unconditional fallback** (current 26.3 behavior) — never regress basic visibility.
2. **Prototype layering:**
   - **P0 (safe):** port `ObjMesh` + `WheelLights` logic as 26.3-ready classes (Identifier/resource APIs adjusted conceptually), add mesh reload/caching design, and wire *CPU-lit OBJ custom-geometry* submission path (entity-cutout-like) behind config/capability flag. This restores mesh fidelity/spoke animation/better lighting without requiring the PBR uniform pipeline.
   - **P1 (shader, incremental):** introduce `WHEEL_METAL` `RenderPipeline`/`RenderType` mirroring slash/impact registration patterns; start with minimal uniform set (proj/camera/centre/sky/sun/params/sampler) and expand to light blob arrays once bind layout is proven. Gate on `visual.wheelMetalShader` and fall back on pipeline/shader-unavailable.
   - **P2 (parity):** darkness glow parity, exact sun-disc/light occlusion parity, per-remote-player glow limitation documented/handled, performance tuning (cache, allocation-free hot path).
3. **Feature flagging:** `wheelObjMeshEnabled`/`wheelMetalShaderEnabled` (names per 26.3 config) defaulting to safe values; runtime fallback chain `shader OBJ -> CPU-lit OBJ -> baked model`.
4. **Validation targets:** shader compile/load log clean, no silent invisibility (camera/view-proj subtraction verified), reversed-Z depth correct, mesh reload on F3+T, logout cache clear, no per-frame heavy allocations, remote/local player correctness.

## Prototype artifacts produced in this worktree

Because this worktree is a **1.21.1** checkout, 26.3-API code cannot be compiled here without breaking the build. To satisfy "prototype/fallback path" concretely, prototype 26.3-adapted sources and notes are placed under `docs/prototype-26.3/`:

- `WheelRenderer26_3Prototype.java` — structure showing 26.3 `AvatarRenderStateModifier` + `SubmitNodeCollector` render flow, render-state keys, fallback chain (`shader/custom OBJ -> baked`) and integration points for ObjMesh/WheelLights/animation.
- `ModRenderPipelinesWheelMetalPrototype.java` / `ModRenderTypesWheelMetalPrototype.java` — pipeline/render-type registration skeleton following 26.3 `RenderPipeline`/`RenderSetup`/`BindGroupLayouts` patterns.
- `ObjMesh26_3Notes.md` / `WheelLights26_3Notes.md` — portability notes and expected API substitutions for 26.3.

These are **reference prototypes** (not wired into the 1.21.1 build) intended to be transplanted into the 26.3 branch/worktree (`port/26.3-sync` / render followup) with compile fixes against actual 26.3 APIs.

## Recommended next implementation steps on 26.3

1. Copy/adapt `ObjMesh` and `WheelLights` to 26.3 package/API names; add 26.3 reload hook and cache invalidation.
2. Extend `ModRenderPipelines`/`ModRenderTypes` with `WHEEL_METAL` pipeline + render type; port/adapt shader assets to 26.3 schema and verify `gl_Position`/view-proj/camera subtraction in 26.3 matrix space.
3. Rework `WheelRenderer` to keep baked fallback and add `submitCustomGeometry` CPU-lit OBJ path (P0), then shader path (P1) with uniform buffer/bind-group implementation.
4. Populate required render-state fields in modifier (wearing/count/time/pose hints/light/glow inputs) and validate local/remote players.
5. Runtime checks: F3+T reload, `wheelMetalShader` toggle, logout/world switch, cave/day/night/torch scenes, performance/allocation sanity.
