# Smoke tests (headless)

Builds every version, starts a dedicated server, launches a client under Xvfb, waits for the real `joined the game` signal, then takes a screenshot.

## Requirements

- Linux with `Xvfb`, `xdotool`, `ImageMagick import` (or grim on Wayland), Java.
- Gradle caches warmed (first run downloads Minecraft/NeoForge).
- No display needed: the script forces `DISPLAY=:92` and clears Wayland vars.

## Run

```sh
# one version
mkdir -p /mnt/Barracuda/tmp/opencode/smoke/logs
python3 tools/smoke/smoke.py --workdir /path/to/worktree --tag 1.21.1 --stage all --display :92

# batch (file lines: "<tag> <workdir>")
SMOKE_WORKDIR=/mnt/Barracuda/tmp/opencode/smoke bash tools/smoke/run-all.sh queue.txt
```

Reports/screenshots go to `$SMOKE_WORKDIR/logs/<tag>-report.json` and `<tag>-world.png`.

## Notes

- Quickplay: branches with `AW_QUICKPLAY` in `build.gradle` use it; others fall back to `quickplay.init.gradle`.
- The script seeds `onboardAccessibility:false` and neutral server properties (`online-mode=false`, whitelist off).
- It stops Gradle daemons before/after client runs so a stale daemon cannot leak the wrong DISPLAY.
- `scan-modbus.py` is a helper to find `@EventBusSubscriber` bus mismatches for NeoForge 20.4.
