# ObjMesh 26.3 portability notes (prototype)

`client/ObjMesh` in 1.21.1 is **pure Java parsing/math** (BufferedReader, arrays, no MC render APIs). Porting to 26.3 is low-risk:

- **Keep unchanged:** `STRIDE`, vertex layout (pos, uv, normal, vertex color), OBJ parsing (`v/vt/vn/f`), negative index handling, fan triangulation, centering, radius/height, `corners()` triangle soup, `quadCorners()` degenerate-quad repack, flat-vs-smooth normal selection, NaN/degenerate guards.
- **API touch points:** none inside the class; only callers change (resource reload API, `Identifier` paths, render submission).
- **Reload in 26.3:** replace `SimplePreparableReloadListener` + `RegisterClientReloadListenersEvent` wiring with 26.3 client reload registration/listener types. Ensure parse happens off render thread and result swapped atomically (`volatile` mesh) as in 1.21.1.
- **Resource location:** `ResourceLocation.fromNamespaceAndPath(MODID, "models/entity/dharma_chakra.obj")` -> `Identifier.fromNamespaceAndPath(...)`.
- **Usage in 26.3 submit flow:** for `submitCustomGeometry`/custom mesh emission, vertices may be emitted directly as triangles (preferred for custom pipeline) rather than QUADS; `quadCorners()` remains relevant only if targeting a QUADS-mode consumer. Confirm expected winding/depth with reversed-Z pipeline.
- **Validation:** existing `ObjMeshTests` (structure/pinning expectations) should be ported/adapted to 26.3 test harness where available.
