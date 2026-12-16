#!/usr/bin/env python3
"""Headless smoke test for one mod worktree: build, dedicated server, client join, screenshot."""
import argparse, json, os, re, shutil, signal, socket, subprocess, sys, time
from pathlib import Path

ROOT = Path(__file__).resolve().parent
# scratch/build workspace (can be large); override with SMOKE_WORKDIR
WORK = Path(os.environ.get("SMOKE_WORKDIR", "/mnt/Barracuda/tmp/opencode/smoke"))
LOGS = WORK / "logs"
QUICKPLAY_INIT = str(ROOT / "quickplay.init.gradle")
NET_ERR = re.compile(r"(Could not resolve|Could not GET|Could not get resource|Read timed out|"
                     r"Connection reset|Remote host terminated|Failed to download|eof occurred|"
                     r"timed out|SocketTimeoutException)")


def stamp(msg):
    print(time.strftime("[%H:%M:%S]"), msg, flush=True)


def env_for(display):
    e = dict(os.environ)
    for k in ("WAYLAND_DISPLAY", "WAYLAND_SOCKET"):
        e.pop(k, None)
    e["DISPLAY"] = display
    e["LIBGL_ALWAYS_SOFTWARE"] = "1"
    flite = "/mnt/Barracuda/tmp/opencode/flite/lib"
    if Path(flite).is_dir():
        e["LD_LIBRARY_PATH"] = flite + (":" + e["LD_LIBRARY_PATH"] if e.get("LD_LIBRARY_PATH") else "")
    return e


def display_ready(display):
    num = display.lstrip(":")
    lock, sock = Path(f"/tmp/.X{num}-lock"), Path(f"/tmp/.X11-unix/X{num}")
    alive = False
    if lock.exists():
        try:
            pid = int(lock.read_text().split()[0])
            alive = Path(f"/proc/{pid}").exists()
        except Exception:
            alive = False
    if sock.exists() and alive:
        return True
    lock.unlink(missing_ok=True)
    sock.unlink(missing_ok=True)
    subprocess.Popen(["Xvfb", display, "-screen", "0", "1280x720x24", "-nolisten", "tcp"],
                     stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
    for _ in range(100):
        if sock.exists():
            return True
        time.sleep(0.1)
    return False


def kill_tree(p, grace=15):
    if p is None or p.poll() is not None:
        return
    try:
        os.killpg(os.getpgid(p.pid), signal.SIGTERM)
    except ProcessLookupError:
        return
    try:
        p.wait(grace)
    except subprocess.TimeoutExpired:
        try:
            os.killpg(os.getpgid(p.pid), signal.SIGKILL)
        except ProcessLookupError:
            pass


def gradle_stop(wd, env):
    try:
        subprocess.run(["./gradlew", "--stop"], cwd=wd, env=env,
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=120)
    except Exception:
        pass


def read(path):
    try:
        return Path(path).read_text(errors="replace")
    except Exception:
        return ""


def interesting_errors(text):
    keep = []
    for line in text.splitlines():
        low = line.lower()
        if any(s in low for s in ("kqueue", "only supported on osx", "server.properties",
                                  "spawn placement", "does use it's callbackinforeturnable",
                                  "nativedispatcher")):
            continue
        if ("fatal" in low or "invalidinjection" in low or "mixin apply for mod" in low
                or "crash report saved" in low or "exception in thread" in low
                or "failed to start the minecraft game" in low or "error:" in low):
            keep.append(line.strip()[:300])
    return keep[-12:]


def quickplay_script(wd):
    if "AW_QUICKPLAY" not in read(Path(wd) / "build.gradle"):
        return ["--init-script", QUICKPLAY_INIT]
    return []


def build_stage(wd, tag, display, timeout=2400):
    logf = LOGS / f"{tag}-build.log"
    env = env_for(display)
    for attempt in range(1, 5):
        t0 = time.time()
        try:
            with open(logf, "w") as f:
                rc = subprocess.run(["./gradlew", "--console=plain",
                                     "-Dorg.gradle.internal.http.connectionTimeout=30000",
                                     "-Dorg.gradle.internal.http.socketTimeout=60000",
                                     "build"],
                                    cwd=wd, env=env, stdout=f, stderr=subprocess.STDOUT,
                                    timeout=timeout).returncode
        except subprocess.TimeoutExpired:
            return {"ok": False, "seconds": int(time.time() - t0), "attempts": attempt,
                    "log": str(logf), "errors": ["build timed out"]}
        secs = int(time.time() - t0)
        text = read(logf)
        if rc == 0:
            stamp(f"{tag}: build OK in {secs}s")
            return {"ok": True, "seconds": secs, "attempts": attempt, "log": str(logf)}
        if attempt < 4 and NET_ERR.search(text):
            stamp(f"{tag}: build hit network error, retry in 10s")
            time.sleep(10)
            continue
        stamp(f"{tag}: build FAILED")
        return {"ok": False, "seconds": secs, "attempts": attempt, "log": str(logf),
                "errors": interesting_errors(text) or ["build failed"]}
    return {"ok": False, "attempts": 4, "log": str(logf), "errors": ["build failed"]}


def game_dir(wd, kind):
    # NeoGradle launches from runs/<kind>; create it so a checked-in legacy run/ cannot win the probe.
    (Path(wd) / "runs" / kind).mkdir(parents=True, exist_ok=True)
    for cand in (Path(wd) / "runs" / kind, Path(wd) / "run" / kind,
                 Path(wd) / "run", Path(wd)):
        if (cand / "server.properties").is_file() or (cand / "options.txt").is_file():
            return cand
    return Path(wd) / "runs" / kind



MODS_DIR = ROOT / "mods"


def install_mods(wd, *dirs):
    """Copy dev-only mod jars (Curios) matching this tree's curios_version."""
    import re
    import shutil
    jars = []
    gp = Path(wd) / "gradle.properties"
    version = ""
    if gp.is_file():
        m = re.search(r"^curios_version\s*=\s*(\S+)", gp.read_text(), re.M)
        version = m.group(1) if m else ""
    mc = version.split("+")[-1] if "+" in version else ""
    if MODS_DIR.is_dir():
        all_jars = sorted(MODS_DIR.glob("*.jar"))
        jars = [j for j in all_jars if version and version in j.name]
        if not jars and mc:
            # pick a single best match for this MC version (prefer highest name = newest)
            matches = [j for j in all_jars if ("+" + mc) in j.name or j.name.endswith(mc + ".jar")]
            jars = [matches[-1]] if matches else []
        # no curios_version declared -> this tree does not use Curios at runtime
    for d in dirs:
        if not jars:
            continue
        m = Path(d) / "mods"
        m.mkdir(parents=True, exist_ok=True)
        for j in jars:
            dst = m / j.name
            if not dst.exists() or dst.stat().st_mtime < j.stat().st_mtime:
                shutil.copy2(j, dst)


def tracked(wd, path):
    r = subprocess.run(["git", "-C", str(wd), "ls-files", "--", str(path)], capture_output=True, text=True)
    return bool(r.stdout.strip())


def prepare_server(wd):
    srv = game_dir(wd, "server")
    srv.mkdir(parents=True, exist_ok=True)
    (srv / "eula.txt").write_text("eula=true\n")
    # A world saved by a different mod version cannot be read back: the attachment codec changes
    # between branches, so the player is kicked with "Invalid player data".
    shutil.rmtree(srv / "world", ignore_errors=True)
    sp = srv / "server.properties"
    kv = {}
    for line in read(sp).splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            k, v = line.split("=", 1)
            kv[k.strip()] = v.strip()
    kv.update({"online-mode": "false", "white-list": "false", "pause-when-empty-seconds": "0",
               "server-port": "25565", "spawn-protection": "0", "max-players": "4",
               "view-distance": "5", "simulation-distance": "5", "motd": "smoke",
               "enable-rcon": "false"})
    content = "\n".join(f"{k}={v}" for k, v in kv.items()) + "\n"
    sp.write_text(content)
    # legacy MDG launches the server with --gameDir . from its own working dir,
    # which has been both the worktree root and run/ across versions.
    for extra in (Path(wd), Path(wd) / "run", Path(wd) / "runs" / "server"):
        extra.mkdir(parents=True, exist_ok=True)
        (extra / "eula.txt").write_text("eula=true\n")
        (extra / "server.properties").write_text(content)
    # 26.x runs the server from run/<kind>; runs/<kind> is ignored there, so the properties above
    # land in a directory the game never reads and it boots with white-list on (join refused).
    # Never write into a git-tracked run/ (1.21.1 ships one, dev world included).
    for kind in ("server", "client"):
        d = Path(wd) / "run" / kind
        if d.is_dir() and not tracked(wd, d):
            (d / "eula.txt").write_text("eula=true\n")
            (d / "server.properties").write_text(content)
            shutil.rmtree(d / "world", ignore_errors=True)
    install_mods(wd, srv, Path(wd), Path(wd) / "run", Path(wd) / "runs" / "server")
    for f in ("ops.json", "whitelist.json", "banned-players.json", "banned-ips.json"):
        p = srv / f
        if p.exists():
            p.write_text("[]\n")


def prepare_client(wd):
    install_mods(wd, Path(wd) / "runs" / "client", Path(wd) / "run" / "client",
                 Path(wd) / "run", Path(wd))
    for cli in (Path(wd) / "runs" / "client", Path(wd) / "run" / "client"):
        cli.mkdir(parents=True, exist_ok=True)
        opt = cli / "options.txt"
        lines, seen = [], False
        for line in read(opt).splitlines():
            if line.startswith("onboardAccessibility:"):
                line = "onboardAccessibility:false"
                seen = True
            lines.append(line)
        if not seen:
            lines.append("onboardAccessibility:false")
        opt.write_text("\n".join(lines) + "\n")


def screenshot(display, path):
    try:
        subprocess.run(["import", "-display", display, "-window", "root", str(path)],
                       timeout=60, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    except Exception:
        pass
    try:
        return path.exists() and path.stat().st_size > 1000
    except Exception:
        return False


def find_client_pid(wd):
    wd = str(wd)
    for d in Path("/proc").iterdir():
        if not d.name.isdigit():
            continue
        try:
            cmd = (d / "cmdline").read_bytes().replace(b"\0", b" ").decode(errors="replace")
        except Exception:
            continue
        if "forgeclientdev" in cmd and "java" in cmd:
            return d.name
    return None


def dump_jstack(wd, tag):
    pid = find_client_pid(wd)
    if not pid:
        return None
    out = LOGS / f"{tag}-jstack.txt"
    try:
        r = subprocess.run(["jstack", pid], capture_output=True, text=True, timeout=60)
        out.write_text(r.stdout)
        return str(out)
    except Exception:
        return None


def run_stage(wd, tag, display, server_timeout=240, join_timeout=240):
    env = env_for(display)
    gradle_stop(wd, env)
    prepare_server(wd)
    slog, clog = LOGS / f"{tag}-server.log", LOGS / f"{tag}-client.log"
    shot_path = LOGS / f"{tag}-world.png"
    shot_path.unlink(missing_ok=True)
    sp = cp = None
    server = {"ok": False}
    client = {"ok": False, "joined": False, "screenshot": str(shot_path)}
    try:
        sf = open(slog, "w")
        sp = subprocess.Popen(["./gradlew", "runServer", "--console=plain"], cwd=wd, env=env,
                              stdout=sf, stderr=subprocess.STDOUT, start_new_session=True)
        t0 = time.time()
        while time.time() - t0 < server_timeout:
            txt = read(slog)
            if "Done (" in txt or "Done!" in txt:
                server = {"ok": True, "ready_seconds": int(time.time() - t0), "log": str(slog)}
                break
            if sp.poll() is not None or "Failed to start" in txt or "Crash report" in txt:
                break
            time.sleep(1)
        if not server["ok"]:
            server.update(log=str(slog), errors=interesting_errors(read(slog)) or ["server did not start"])
            stamp(f"{tag}: server FAILED")
            return {"server": server, "client": client}

        stamp(f"{tag}: server ready in {server['ready_seconds']}s")
        prepare_client(wd)
        cf = open(clog, "w")
        cmd = ["./gradlew"] + quickplay_script(wd) + ["runClient", "--console=plain"]
        cp = subprocess.Popen(cmd, cwd=wd,
                              env={**env, "AW_QUICKPLAY": "multiplayer/127.0.0.1:25565"},
                              stdout=cf, stderr=subprocess.STDOUT, start_new_session=True)
        t0 = time.time()
        while time.time() - t0 < join_timeout:
            if "joined the game" in read(slog):
                client.update(ok=True, joined=True, join_seconds=int(time.time() - t0), log=str(clog))
                break
            if cp.poll() is not None:
                break
            time.sleep(1)
        if client["joined"]:
            stamp(f"{tag}: client joined in {client['join_seconds']}s")
            time.sleep(6)
            client["screenshot_ok"] = screenshot(display, shot_path)
        else:
            client["screenshot_ok"] = screenshot(display, shot_path)
            client["jstack"] = dump_jstack(wd, tag)
            client["errors"] = interesting_errors(read(clog)) or ["client did not join"]
            stamp(f"{tag}: client FAILED to join")
        return {"server": server, "client": client}
    finally:
        kill_tree(cp)
        kill_tree(sp)
        gradle_stop(wd, env)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--workdir", required=True)
    ap.add_argument("--tag", required=True)
    ap.add_argument("--stage", default="all", choices=("build", "run", "all"))
    ap.add_argument("--display", default=":92")
    ap.add_argument("--join-timeout", type=int, default=240)
    ap.add_argument("--server-timeout", type=int, default=240)
    args = ap.parse_args()
    LOGS.mkdir(parents=True, exist_ok=True)
    wd = Path(args.workdir)
    if not wd.is_dir():
        sys.exit(f"no workdir: {wd}")
    report = {"tag": args.tag, "workdir": str(wd), "at": time.strftime("%Y-%m-%d %H:%M:%S")}
    if not display_ready(args.display):
        report["display"] = {"ok": False}
        (LOGS / f"{args.tag}-report.json").write_text(json.dumps(report, indent=2))
        sys.exit(f"display {args.display} not ready")
    if args.stage in ("build", "all"):
        report["build"] = build_stage(wd, args.tag, args.display)
    if args.stage in ("run", "all") and report.get("build", {}).get("ok", True):
        stamp(f"{args.tag}: server start")
        report.update(run_stage(wd, args.tag, args.display,
                                server_timeout=args.server_timeout, join_timeout=args.join_timeout))
    rp = LOGS / f"{args.tag}-report.json"
    rp.write_text(json.dumps(report, indent=2))
    c = report.get("client", {})
    ok = report.get("build", {}).get("ok", True) and report.get("server", {}).get("ok") and c.get("joined")
    stamp(f"{args.tag}: {'PASS' if ok else 'FAIL'} -> {rp}")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
