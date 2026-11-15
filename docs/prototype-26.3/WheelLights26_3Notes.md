# WheelLights 26.3 portability notes (prototype)

`client/WheelLights` gathers nearby emissive blocks for reflected light blobs in `wheel_metal`. Mostly portable world-query logic:

- **Core logic portable:** radius-8 scan, score `emission/(1+dist^2)`, top 8 sources, per-block-position cache with refresh/eviction, occlusion raycast (allow self-hit within ~0.6 blocks), color/radius classification by block path with warm default, session clear on logout/world change.
- **Likely 26.3 API checks/renames:** `ClientLevel`, `BlockPos.MutableBlockPos`, `level.getGameTime()`, `state.getLightEmission()`, `level.getBlockState`, `level.clip(new ClipContext(...))`, `ClipContext.Block/Fluid`, `HitResult.Type`, `BuiltInRegistries.BLOCK.getKey`, `Minecraft.getInstance().player` access. Most are stable across 1.21.1->26.3 but verify method names/signatures.
- **Integration constraints:** shader path needs 8 lights as uniform data (1.21.1 used 16 separate vec4 uniforms; 26.3 prototype should prefer a packed uniform buffer/array in bind group). `occlude()` currently reuses player as clip context entity - confirm 26.3 `ClipContext` constructor requirements.
- **Fallback relevance:** only needed for shader/PBR-style reflections. CPU-lit OBJ fallback and baked model path do not require `WheelLights`.
- **Performance:** keep scan cached (4 ticks) and bounded (17^3 checks, 8 results, 1 ray per kept source) as in 1.21.1.
