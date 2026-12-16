# Changelog

## 0.3.1 (unreleased)

### Added
- Time Warp ability ported to the 26.3/26.4 line (active ability, state sync, warp VFX/sound hooks).
- In-zone Time Warp screen tint/grading when the local player is inside the field.

### Fixed
- 1.21.2 dev runs: the embedded Curios API lives in the branch's own build directory, so the mod's own
  module can load it (`NoClassDefFoundError: ICurioItem`) and no Curios classes leak into the shared
  `build/` where they break every later checkout.
- 26.3/26.4: retargeted Time Warp mixins to the 26.3/26.4 entity/render/command APIs (lerp path, particle group tick, server-entity interval, render-state partial tick, lava-swim travel, command argument/suggestion builders, render pipeline registration).
- 26.3: padded cache no longer makes the player attachment unsaveable.

### Porting / verification
- Smoke harness clears the dev world before a run: a world saved by another version kicks the player
  with "Invalid player data".
- Headless smoke harness added under `tools/smoke/` (Xvfb + dedicated server + quickplay client, join/screenshot report).
- Smoke-verified launch + world join for: 1.20.1, 1.20.2, 1.20.4, 1.20.6, 1.21, 1.21.1, 1.21.2, 1.21.4, 1.21.5, 1.21.6, 1.21.8, 1.21.9, 1.21.11, 26.3, 26.4.
- Port fixes required for smoke green: 1.20.1/1.20.2 effect attribute UUID ids; 1.20.4 mod-bus subscriber/registrar wiring; 1.21.4 Time Warp shader binding; 1.21.9/1.21.11 gametest registration no longer breaks registry sync on join; 1.20.2 Draconic Evolution dependency optional; 1.20.1/1.21 Curios runtime stripped for the no-Curios/legacy-dev runtime path.

## 0.2.0

- Previous release (see git tag `v0.2.0`).
