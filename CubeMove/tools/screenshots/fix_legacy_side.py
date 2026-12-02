import pathlib
import sys
import zipfile

root = pathlib.Path.home() / ".gradle/caches/forge_gradle"
entry = "net/minecraftforge/fml/relauncher/Side.class"
official = list(root.rglob("forge-1.12.2-14.23.5.2860-universal.jar"))
if not official:
    raise SystemExit("Official Forge universal jar was not downloaded")
with zipfile.ZipFile(official[0]) as z:
    side = z.read(entry)
assert b"BUKKIT" not in side and b"CLIENT" in side and b"SERVER" in side
jars = list(root.rglob("forge-1.12.2-14.23.5.2860_mapped_stable_39-1.12.jar"))
if not jars:
    raise SystemExit("Mapped Forge jar missing")
for jar in jars:
    with zipfile.ZipFile(jar) as source:
        original = source.read(entry)
        if b"BUKKIT" not in original:
            print("Forge Side already correct:", jar)
            continue
        target = jar.with_suffix(".tmp")
        with zipfile.ZipFile(target, "w") as out:
            for info in source.infolist():
                out.writestr(info, side if info.filename == entry else source.read(info.filename))
    target.replace(jar)
    print("Restored official Forge Side in development jar:", jar)
