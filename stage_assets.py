#!/usr/bin/env python3
"""Готовит ресурсы и платформенный код Android для упаковки в APK."""

from __future__ import annotations

import argparse
import os
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent
ASSET_GROUPS = (
    ("textures", Path()),
    ("fonts", Path("fonts")),
    ("audio", Path("sounds")),
)


def copy_asset_group(source: Path, destination: Path, prefix: Path) -> list[Path]:
    staged: list[Path] = []
    if not source.is_dir():
        return staged

    for path in sorted(source.rglob("*")):
        relative = path.relative_to(source)
        target_relative = prefix / relative
        target = destination / target_relative
        if path.is_symlink():
            raise ValueError(f"Ссылки в ресурсах не поддерживаются: {relative}")
        if path.is_dir():
            target.mkdir(parents=True, exist_ok=True)
        elif path.name != ".gitkeep":
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(path, target)
            staged.append(target_relative)
    return staged


def stage_assets(source: Path, destination: Path) -> list[Path]:
    """Создаёт чистое дерево ресурсов в формате Android APK."""
    source = source.resolve()
    destination = destination.resolve()
    if not source.is_dir():
        raise ValueError(f"Каталог ресурсов не найден: {source}")
    if source == destination or source in destination.parents or destination in source.parents:
        raise ValueError("Каталоги исходных и подготовленных ресурсов не должны пересекаться")

    shutil.rmtree(destination, ignore_errors=True)
    destination.mkdir(parents=True)
    staged: list[Path] = []
    for directory, prefix in ASSET_GROUPS:
        staged += copy_asset_group(source / directory, destination, prefix)
    if not staged:
        raise ValueError(f"В каталоге нет ресурсов для APK: {source}")
    return staged


def find_android_jar(sdk: Path) -> Path:
    """Находит установленный android.jar (API 35, 34 или старший доступный)."""
    for api in ("android-35", "android-34", "android-36", "android-37.0"):
        candidate = sdk / "platforms" / api / "android.jar"
        if candidate.is_file():
            return candidate
    platforms_dir = sdk / "platforms"
    if platforms_dir.is_dir():
        found = sorted(platforms_dir.glob("android-*/android.jar"), reverse=True)
        if found:
            return found[0]
    raise ValueError(f"Android platform android.jar не установлен в {platforms_dir}")


def find_build_tool(sdk: Path, tool_name: str) -> Path:
    """Находит утилиту Android build-tools (34.0.0 или доступную версию)."""
    preferred = sdk / "build-tools" / "34.0.0" / tool_name
    if preferred.is_file():
        return preferred
    bt_dir = sdk / "build-tools"
    if bt_dir.is_dir():
        found = sorted(bt_dir.glob(f"*/{tool_name}"), reverse=True)
        if found:
            return found[0]
    raise ValueError(f"Android build-tools ({tool_name}) не установлен в {bt_dir}")


def build_android_activity(source: Path, apk_root: Path) -> Path | None:
    """Собирает Android-лаунчер и системный мост в classes.dex."""
    sources = sorted(source.rglob("*.java")) if source.is_dir() else []
    if not sources:
        return None

    sdk_value = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk_value:
        print("Android SDK не найден; компиляция Java-моста пропущена")
        return None

    sdk = Path(sdk_value).resolve()
    android_jar = find_android_jar(sdk)
    d8 = find_build_tool(sdk, "d8")
    javac = shutil.which("javac")
    if not javac:
        java_home = os.environ.get("JAVA_HOME")
        if java_home and (Path(java_home) / "bin" / "javac").is_file():
            javac = str(Path(java_home) / "bin" / "javac")
    if not javac:
        raise ValueError("javac не найден")

    apk_root = apk_root.resolve()
    classes_dir = apk_root / ".java-classes"
    dex_dir = apk_root / ".java-dex"
    shutil.rmtree(classes_dir, ignore_errors=True)
    shutil.rmtree(dex_dir, ignore_errors=True)
    classes_dir.mkdir(parents=True)
    dex_dir.mkdir(parents=True)
    try:
        subprocess.run(
            [
                javac,
                "-source",
                "8",
                "-target",
                "8",
                "-bootclasspath",
                str(android_jar),
                "-d",
                str(classes_dir),
                *(str(path) for path in sources),
            ],
            check=True,
        )
        class_files = sorted(classes_dir.rglob("*.class"))
        if not class_files:
            raise ValueError("javac не создал class-файлы")
        subprocess.run(
            [str(d8), "--min-api", "26", "--output", str(dex_dir), *(str(path) for path in class_files)],
            check=True,
        )
        generated = dex_dir / "classes.dex"
        if not generated.is_file():
            raise ValueError("d8 не создал classes.dex")
        destination = apk_root / "classes.dex"
        shutil.copy2(generated, destination)
        return destination
    finally:
        shutil.rmtree(classes_dir, ignore_errors=True)
        shutil.rmtree(dex_dir, ignore_errors=True)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Подготовить ресурсы игры для APK.")
    parser.add_argument("source", nargs="?", default="assets")
    parser.add_argument("destination", nargs="?", default="staging/assets")
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    try:
        destination = Path(args.destination)
        staged = stage_assets(Path(args.source), destination)
        java_source = ROOT / "platform" / "android" / "java"
        dex = build_android_activity(java_source, destination.parent)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        print(f"Ошибка: {error}", file=sys.stderr)
        return 1

    print(f"Подготовлено ресурсов: {len(staged)}; каталог: {args.destination}")
    for path in staged:
        print(f"  {path.as_posix()}")
    if dex:
        print(f"Собран Android-мост: {dex}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
