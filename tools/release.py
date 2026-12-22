"""Prepare GitHub Actions release builds and one CurseForge upload per verified JAR."""

import argparse
import json
from pathlib import Path
import re
import shutil

import ports


def parse_tag(tag):
    match = re.fullmatch(r"(alpha|beta|release)-([0-9]+\.[0-9]+\.[0-9]+)", tag)
    if not match:
        raise ValueError("Expected a tag such as alpha-1.0.3, beta-1.0.3 or release-1.0.3")
    return match.groups()


def uploads(version):
    # 同一组共享构建产物，但 CurseForge 要为每个游戏版本创建独立的主文件。
    for group in ports.build_matrix(ports.targets()):
        for name in group["targets"].split():
            loader, minecraft = name.split("-")
            yield {
                "artifact": f"{loader}-{group['series']}",
                "file": ports.jar_name(name, version),
                "loader": loader,
                "minecraft": minecraft,
                "java": ports.java_version(ports.game_version(name)),
            }


def configure(version):
    # 独立的 Forge 工程直接读取根属性文件，单用 -Pmod_version 无法覆盖它们。
    # 只在发布任务的临时检出目录中改写，随后启动的 Gradle 和 JAR 校验器读取同一版本。
    path = ports.ROOT / "gradle.properties"
    content, changes = re.subn(r"(?m)^mod_version=.*$", f"mod_version={version}", path.read_text(encoding="utf-8"))
    if changes != 1:
        raise ValueError("Expected exactly one mod_version in gradle.properties")
    path.write_text(content, encoding="utf-8")


def stage(directory, names):
    projects = ports.targets()
    directory.mkdir(parents=True)
    for name in names:
        # 精确选取通过校验的发布包，排除同目录的开发包和源码包。
        jar = projects[name] / "build" / "libs" / ports.jar_name(name, ports.VERSION)
        shutil.copyfile(jar, directory / jar.name)


def check(directory, channel, version):
    # 先核对全部分组，避免上传到一半才发现遗漏的文件或混入的开发包。
    files = list(uploads(version))
    expected = {directory / item["artifact"] / item["file"] for item in files}
    actual = {path for path in directory.rglob("*") if path.is_file()}
    if not files or len(expected) != len(files) or expected != actual:
        raise ValueError(f"Invalid release set. Missing: {expected - actual}. Unexpected: {actual - expected}")
    print(f"### CurseForge · {channel.title()} · {version} · {len(files)} JARs\n")
    print("| Minecraft | Loader | Java | File |")
    print("| :--- | :--- | :---: | :--- |")
    for item in files:
        print(f"| {item['minecraft']} | {item['loader']} | {item['java']} | `{item['file']}` |")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("plan").add_argument("tag")
    commands.add_parser("configure").add_argument("tag")
    collect = commands.add_parser("stage")
    collect.add_argument("directory", type=Path)
    collect.add_argument("targets", nargs="+")
    validate = commands.add_parser("check")
    validate.add_argument("tag")
    validate.add_argument("directory", type=Path)
    args = parser.parse_args()
    if args.command == "stage":
        stage(args.directory, args.targets)
        return

    channel, version = parse_tag(args.tag)
    if args.command == "configure":
        configure(version)
    elif args.command == "check":
        check(args.directory, channel, version)
    else:
        print(f"channel={channel}")
        print(f"version={version}")
        print("uploads=" + json.dumps(list(uploads(version))))


if __name__ == "__main__":
    main()
