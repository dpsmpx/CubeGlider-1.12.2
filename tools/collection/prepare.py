"""Create disposable Forge dev workspace with all four mods; never mutate source modules."""
from pathlib import Path
import shutil
import json

root = Path(__file__).resolve().parents[2]
target = root / ".collection-ci"
assert not target.exists(), "Use a clean checkout"
target.mkdir()
mods = ("CubeGlider", "CubeMove", "Skillful", "CWChar")
for name in ("build.gradle", "settings.gradle", "gradlew", "gradlew.bat", "gradle.properties"):
    shutil.copy2(root / "CubeGlider" / name, target / name)
shutil.copytree(root / "CubeGlider/gradle", target / "gradle")
java = target / "src/main/java"
resources = target / "src/main/resources"
java.mkdir(parents=True)
resources.mkdir(parents=True)
meta = []
for mod in mods:
    source = root / mod / "src/main"
    for file in (source / "java").rglob("*.java"):
        dest = java / file.relative_to(source / "java")
        assert not dest.exists(), dest
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(file, dest)
    for file in (source / "resources").rglob("*"):
        if not file.is_file():
            continue
        rel = file.relative_to(source / "resources")
        if str(rel) == "mcmod.info":
            meta.extend(json.loads(file.read_text(encoding="utf-8").replace("${version}", "1.0.0").replace("${mcversion}", "1.12.2")))
            continue
        dest = resources / rel
        assert not dest.exists(), dest
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(file, dest)
assert {x["modid"] for x in meta} == {"cubeglider","cubemove","skillful","cwchar"}
(resources / "mcmod.info").write_text(json.dumps(meta, ensure_ascii=False), encoding="utf-8")
fixture = java / "com/cubeglider/tools/CollectionSmoke.java"
fixture.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(root / "tools/collection/CollectionSmoke.java", fixture)
print("Created", target)
