"""Build and verify the GOC Strike release JARs with the repository wrapper."""

import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tomllib
from zipfile import BadZipFile, ZipFile

ROOT = Path(__file__).resolve().parents[1]
PROPERTIES = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text(encoding="utf-8").splitlines()
                  if "=" in line and not line.startswith("#"))
REFERENCE = "neoforge-" + PROPERTIES["minecraft_version"]
VERSION = PROPERTIES["mod_version"]
ASSETS = "assets/gocstrike/"
ITEMS = ("thaumaturgic_strike", "damocles_sword")


def game_version(name):
    return tuple(map(int, name.split("-")[1].split(".")))


def targets():
    projects = {path.parent.name: path.parent for path in (ROOT / "ports").glob("*/build.gradle")}
    included = set(re.findall(r"'((?:neo)?forge-[\d.]+)'", (ROOT / "settings.gradle").read_text(encoding="utf-8")))
    standalone = {name for name, path in projects.items() if (path / "settings.gradle").is_file()}
    if included & standalone or included | standalone != projects.keys():
        raise ValueError("Every port must occur exactly once in settings.gradle or have its own settings.gradle")
    projects[REFERENCE] = ROOT
    return dict(sorted(projects.items(), key=lambda entry: game_version(entry[0])))


def build_matrix(names):
    # 同一加载器下按版本号的前两段分组，让 1.21 和 1.21.1 同组，26.1 和 26.2 各自成组。
    groups = {}
    for name in sorted(names, key=game_version):
        loader, version = name.split("-")
        series = ".".join(version.split(".")[:2])
        groups.setdefault((loader, series), []).append(name)
    return [
        {"loader": loader, "series": series, "targets": " ".join(group)}
        for (loader, series), group in groups.items()
    ]


def java_version(mc):
    for minimum, java in [((26,), 25), ((1, 20, 5), 21), ((1, 18), 17), ((1, 17), 16)]:
        if mc >= minimum:
            return java
    return 8


def verify_bloom(z, project, mc, neo_version):
    # Java 编译器无法识别消失的原版着色器。用对应版本的游戏资源核实管线引用和顶点输出。
    artifacts = project / "build/moddev/artifacts"
    if mc >= (26,):
        game = artifacts / f"minecraft-patched-{neo_version}.jar"
    else:
        game = artifacts / f"neoforge-{neo_version}-client-extra-aka-minecraft-resources.jar"
    bloom = z.read("com/xiaoyu/gocstrike/client/StrikeBloom.class")
    with ZipFile(game) as vanilla:
        for shader in ("position_color", "position_tex_color"):
            for ext in ("vsh", "fsh"):
                vanilla.getinfo(f"assets/minecraft/shaders/core/{shader}.{ext}")
        screen = [s for s in ("blit_screen", "screenquad", "screentriangle", "bloom_screen")
                  if ("core/" + s).encode() in bloom]
        if len(screen) != 1:
            raise ValueError(f"Unexpected fullscreen shader references {screen}")
        if screen[0] == "bloom_screen":
            vertex = z.read(ASSETS + "shaders/core/bloom_screen.vsh")
        else:
            vertex = vanilla.read(f"assets/minecraft/shaders/core/{screen[0]}.vsh")
        for name in ("blur", "composite"):
            fragment = z.read(ASSETS + f"shaders/core/bloom_{name}.fsh")
            if b"out vec2 texCoord" not in vertex or b"in vec2 texCoord" not in fragment:
                raise ValueError(f"Missing fullscreen texture coordinates in {name}")
            if (b"layout(location = 0) out vec2 texCoord" in vertex) != (b"layout(location = 0) in vec2 texCoord" in fragment):
                raise ValueError(f"Inconsistent shader interface in {name}")
            if vertex.splitlines()[0] != fragment.splitlines()[0]:
                raise ValueError(f"Inconsistent GLSL versions in {name}")


def verify_legacy_hooks(z, mc):
    # 重映射或合并依赖时丢掉清单属性，会导致模组能加载但防火或配乐失效。
    manifest = z.read("META-INF/MANIFEST.MF").decode("utf-8").replace("\r\n ", "")
    if mc < (1, 13):
        if "FMLCorePlugin: com.xiaoyu.gocstrike.core.FireCorePlugin" not in manifest:
            raise ValueError("Missing dropped item protection entry point")
        for cls in ("core/FireCorePlugin", "core/DropTransformer", "ForgeItemDamage"):
            z.getinfo("com/xiaoyu/gocstrike/" + cls + ".class")
    elif mc < (1, 16):
        hooks = json.loads(z.read("META-INF/coremods.json"))
        z.getinfo(hooks["gocstrike_legacy_hooks"])
        z.getinfo("com/xiaoyu/gocstrike/ForgeItemDamage.class")
    elif mc < (1, 18, 2):
        config = json.loads(z.read("gocstrike.sound.mixins.json"))
        if "MixinConfigs: gocstrike.sound.mixins.json" not in manifest:
            raise ValueError("Missing sound mixin entry point")
        if config["compatibilityLevel"] != f"JAVA_{java_version(mc)}" or not json.loads(z.read(config["refmap"]))["mappings"]:
            raise ValueError("Invalid sound mixin or empty refmap")


def verify_items(z, mc, loader):
    # 1.13 把贴图目录从 items 改为 item，1.21.4 起物品定义再引用物品模型。
    folder = "items" if mc < (1, 13) else "item"
    texture = f"{folder}/thaumaturgic_strike"
    z.getinfo(ASSETS + f"textures/{texture}.png")
    if mc < (1, 8):
        return
    for item in ITEMS:
        if mc >= (1, 21, 4):
            definition = json.loads(z.read(ASSETS + f"items/{item}.json"))
            if definition["model"]["model"] != f"gocstrike:item/{item}":
                raise ValueError(f"Incorrect model reference for {item}")
        model = json.loads(z.read(ASSETS + f"models/item/{item}.json"))
        if item == "thaumaturgic_strike" and model["textures"]["layer0"] != f"gocstrike:{texture}":
            raise ValueError("Incorrect strike icon path")
        for ref in model["textures"].values():
            if ref.startswith("gocstrike:"):
                z.getinfo(ASSETS + "textures/" + ref.removeprefix("gocstrike:") + ".png")
        # 更早的版本用专用物品渲染器或烘焙模型加载剑，不经加载器的 OBJ 插件。
        if item == "damocles_sword" and mc >= (1, 14, 4):
            if model["loader"] != f"{loader}:obj" or model["model"] != "gocstrike:models/item/damocles_sword.obj":
                raise ValueError("Incorrect sword OBJ loader or path")
            material = z.read(ASSETS + "models/item/damocles_sword.mtl").decode("utf-8")
            textures = {line.split()[1] for line in material.splitlines() if line.startswith("map_Kd ")}
            if textures != {model["textures"]["particle"]}:
                raise ValueError("Incorrect texture references in sword material")


def jar_name(name, version):
    return f"gocstrike-{name}-{version}.jar"


def verify(name, project):
    mc = game_version(name)
    loader, minecraft = name.split("-")
    jar = project / "build" / "libs" / jar_name(name, VERSION)
    with ZipFile(jar) as z:
        entries = set(z.namelist())
        if len(entries) != len(z.namelist()) or z.testzip() is not None:
            raise ValueError("Duplicate or damaged JAR entry")
        if mc < (1, 13):
            info = json.loads(z.read("mcmod.info"))[0]
            if (info["modid"], info["version"], info["mcversion"]) != ("gocstrike", VERSION, minecraft):
                raise ValueError("Incorrect mcmod.info")
            if "version.properties" in entries and z.read("version.properties").decode().strip() != f"gocstrike.version={VERSION}":
                raise ValueError("Incorrect version.properties")
        else:
            filename = "neoforge.mods.toml" if loader == "neoforge" else "mods.toml"
            info = tomllib.loads(z.read("META-INF/" + filename).decode("utf-8"))
            mod = info["mods"][0]
            deps = {dep["modId"]: dep["versionRange"] for dep in info["dependencies"]["gocstrike"]}
            if (mod["modId"], mod["version"]) != ("gocstrike", VERSION) or loader not in deps or deps["minecraft"] != f"[{minecraft}]":
                raise ValueError("Incorrect mod ID, version or dependencies")
            if mc >= (1, 21, 5):
                verify_bloom(z, project, mc, deps["neoforge"].removeprefix("[").split(",")[0])

        # 同时检查实体、动画和声音资源，避免共享源码的排除规则误删某个版本的内容。
        package = "com/xiaoyu/gocstrike/"
        for cls in ["GOCStrike", "StrikeEntity", "DamoclesEntity", "DamoclesTimeline", "client/EmplacementAnimation"]:
            z.getinfo(package + cls + ".class")
        for cls in entries:
            if not cls.startswith(package) or not cls.endswith(".class") or "/internal/" in cls:
                continue
            data = z.read(cls)
            if data[:4] != b"\xca\xfe\xba\xbe" or int.from_bytes(data[6:8], "big") != java_version(mc) + 44:
                raise ValueError(f"Wrong Java bytecode version in {cls}")
        for asset in ["animation/emplacement.bin.gz", "models/item/damocles_sword.obj", "textures/goc_seal.png",
                      "sounds/damocles_score.ogg", "sounds/emplacement_score.ogg"]:
            if z.read(ASSETS + asset) != (ROOT / "src/main/resources" / ASSETS / asset).read_bytes():
                raise ValueError(f"Changed or incomplete asset {asset}")
        for path in ["META-INF/licenses/LICENSE", "META-INF/licenses/MODEL_LICENSE.txt",
                     ASSETS + "sounds/damocles_score.credits.md", ASSETS + "sounds/emplacement_score.credits.md"]:
            if not z.read(path).strip():
                raise ValueError(f"Empty notice {path}")
        verify_items(z, mc, loader)
        json.loads(z.read(ASSETS + "subtitles.json"))
        sounds = json.loads(z.read(ASSETS + "sounds.json"))
        for score in ("emplacement_score", "damocles_score"):
            sound = sounds[score]["sounds"][0]
            if sound["name"] != f"gocstrike:{score}" or sound["stream"] is not True:
                raise ValueError(f"Incorrect streaming sound for {score}")
            if mc < (1, 9) and sounds[score]["category"] != "music":
                raise ValueError(f"Missing music category for {score}")
        for locale in (["en_US", "zh_CN"] if mc < (1, 11) else ["en_us", "zh_cn"]):
            lang = ASSETS + "lang/" + locale
            if mc < (1, 13):
                text = z.read(lang + ".lang").decode("utf-8")
                keys = {line.split("=", 1)[0].removesuffix(".name") for line in text.splitlines() if "=" in line}
            else:
                keys = json.loads(z.read(lang + ".json"))
            for item in ITEMS:
                if "item.gocstrike." + item not in keys:
                    raise ValueError(f"Missing translation for {item} in {lang}")
        if mc < (1, 19, 3):
            z.getinfo("com/xiaoyu/gocstrike/internal/joml/Quaternionf.class")
        if mc < (1, 18, 2):
            verify_legacy_hooks(z, mc)
    print(f"Verified {jar.name}", flush=True)


def toolchain_flags():
    homes = {v: os.environ[f"JAVA_HOME_{v}_X64"] for v in (8, 16, 17, 21, 25) if f"JAVA_HOME_{v}_X64" in os.environ}
    if os.name == "nt":
        # Windows 的压缩包安装不一定登记在注册表。按 JDK 自身的版本文件选工具链，不改用户的 JAVA_HOME。
        java_root = Path(os.environ["ProgramFiles"]) / "Java"
        for release in sorted(java_root.glob("*/release")):
            version = re.search(r'^JAVA_VERSION="(?:1\.)?(\d+)', release.read_text(encoding="utf-8"), re.MULTILINE)
            if version and (release.parent / "bin/javac.exe").is_file():
                homes.setdefault(int(version.group(1)), str(release.parent))
    flags = ["-Porg.gradle.java.installations.auto-download=false"]
    if homes:
        flags.append("-Porg.gradle.java.installations.paths=" + ",".join(homes.values()))
    if 25 in homes:
        flags.append("-Dorg.gradle.java.home=" + homes[25])
    return flags


def build(names, projects):
    wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    # 反编译不同版本的游戏会同时占用大量堆内存，按版本串行运行。
    flags = ["--no-parallel", "--max-workers=2", *toolchain_flags()]
    tasks = []
    for name in names:
        project = projects[name]
        if project != ROOT and (project / "settings.gradle").is_file():
            subprocess.run([wrapper, *flags, "-p", project, "build"], cwd=ROOT, check=True)
        else:
            tasks.append(":build" if project == ROOT else f":{name}:build")
    if tasks:
        subprocess.run([wrapper, *flags, *tasks], cwd=ROOT, check=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--matrix", action="store_true", help="Print build groups for GitHub Actions")
    mode.add_argument("--verify-only", action="store_true", help="Check previously built release files")
    parser.add_argument("targets", nargs="*", help="Project names, e.g. forge-1.8.9 neoforge-26.4.1. Defaults to all.")
    args = parser.parse_args()
    projects = targets()
    names = args.targets or list(projects)
    unknown = set(names) - projects.keys()
    if unknown:
        parser.error("Unknown targets: " + ", ".join(sorted(unknown)))
    if args.matrix:
        print(json.dumps(build_matrix(names)))
        return
    if not args.verify_only:
        build(names, projects)
    failures = []
    for name in names:
        try:
            verify(name, projects[name])
        except (BadZipFile, OSError, ValueError, KeyError, IndexError) as exc:
            failures.append(f"{name} - {exc}")
    if failures:
        sys.exit("\n".join(failures))


if __name__ == "__main__":
    main()
