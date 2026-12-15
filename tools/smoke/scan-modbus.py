import re, subprocess, sys, glob
from pathlib import Path

ROOT = Path("/home/alexquasar/.local/share/opencode/worktree/e4296a/ensemble-dark-atlas-mc-version-ports#8du4oo-port-%s/src/main/java/ru/adaptionwheel")
JARS = {
 "1201": glob.glob("/home/alexquasar/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/20.1.*/*/*-universal.jar"),
 "1202": glob.glob("/home/alexquasar/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/20.2.*/*/*-universal.jar"),
 "1204": glob.glob("/home/alexquasar/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/20.4.*/*/*-universal.jar"),
}
cache = {}
def is_modbus(version, fqn):
    key=(version,fqn)
    if key in cache: return cache[key]
    jars=JARS[version]
    ok=False
    if jars:
        for j in jars[:1]:
            out=subprocess.run(["javap","-classpath",j,fqn],capture_output=True,text=True).stdout
            ok="IModBusEvent" in out
    cache[key]=ok
    return ok

for ver in ("1201","1202","1204"):
    root = Path(str(ROOT) % ver)
    hits=[]
    for f in sorted(root.rglob("*.java")):
        text=f.read_text()
        if "@EventBusSubscriber" not in text or "Bus.MOD" in text: continue
        imports = dict(re.findall(r"import ([\w.]+)\.([\w]+);", text))
        # map simple name -> fqn
        simple = {simple: fqn for fqn, simple in imports.items()}
        # also import static? ignore
        for m in re.finditer(r"@SubscribeEvent\s+(?:public|private|protected)?\s*(?:static\s+)?[\w<>\[\], ?]+?\s+(\w+)\s*\(([^)]*)\)", text):
            params = m.group(2)
            ptypes = re.findall(r"([A-Z][\w.]*)\s+\w+$", params.strip()) or re.findall(r"([A-Z][\w.]*)\s+\w+", params)
            for t in ptypes:
                t = t.split(".")[-1]
                fqn = simple.get(t, "net.minecraftforge.eventbus.api.Event" if False else t)
                if not fqn.startswith("net."): continue
                if is_modbus(ver, fqn):
                    hits.append((str(f.relative_to(root)), t))
    print("==",ver)
    for h in sorted(set(hits)): print("  ", h[0], "->", h[1])
