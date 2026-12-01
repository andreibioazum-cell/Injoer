#!/usr/bin/env python3
"""Собирает подписанный APK лаунчера Cubic Battle 4 (Java UI, и при наличии NDK — C-ядро)."""

from __future__ import annotations

import argparse
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
import stage_assets  # noqa: E402


def find_keytool() -> str:
    found = shutil.which("keytool")
    if found:
        return found
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / "keytool"
        if candidate.is_file():
            return str(candidate)
    raise ValueError("keytool не найден (укажите JAVA_HOME или добавьте JDK в PATH)")


def build_native_libs(ndk: Path, staging_dir: Path) -> list[Path]:
    """Собирает libcb_game.so на C99 через Android NDK для основных архитектур."""
    toolchain = ndk / "toolchains" / "llvm" / "prebuilt" / "linux-x86_64" / "bin"
    glue = ndk / "sources" / "android" / "native_app_glue"
    if not toolchain.is_dir() or not glue.is_dir():
        raise ValueError(f"Некорректный каталог Android NDK: {ndk}")

    sources = [
        str(ROOT / "src" / "game" / "game.c"),
        str(ROOT / "src" / "engine" / "runtime.c"),
        str(ROOT / "src" / "platform" / "android" / "android_main.c"),
        str(glue / "android_native_app_glue.c"),
    ]
    common = [
        "-std=c99", "-O3", "-s", "-fPIC", "-shared",
        f"-I{ROOT / 'src'}", f"-I{ROOT}", f"-I{glue}",
        "-landroid", "-llog", "-ldl", "-lm", "-lvulkan",
    ]
    targets = (
        ("arm64-v8a", "aarch64-linux-android26-clang"),
        ("armeabi-v7a", "armv7a-linux-androideabi26-clang"),
        ("x86_64", "x86_64-linux-android26-clang"),
    )
    built: list[Path] = []
    for abi, compiler_name in targets:
        out = staging_dir / "lib" / abi / "libcb_game.so"
        out.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run([str(toolchain / compiler_name), *sources, *common, "-o", str(out)], check=True)
        built.append(out)
    return built


def stage_ui_assets(source_textures: Path, source_fonts: Path, dest_assets: Path) -> None:
    """Копирует облегчённый набор ресурсов для Java-интерфейса лаунчера."""
    shutil.rmtree(dest_assets, ignore_errors=True)
    dest_assets.mkdir(parents=True, exist_ok=True)
    launcher_textures = (
        "icon.png",
        "ordinary_card.png",
        "azum_card.png",
        "santa_card.png",
        "ebuc_card.png",
        "astra_card.png",
    )
    for name in launcher_textures:
        src = source_textures / name
        if src.is_file():
            shutil.copy2(src, dest_assets / name)
    fonts_out = dest_assets / "fonts"
    fonts_out.mkdir(parents=True, exist_ok=True)
    font_file = source_fonts / "ComicRelief-Regular.ttf"
    if font_file.is_file():
        shutil.copy2(font_file, fonts_out / font_file.name)


def build_apk(output_apk: Path, include_native: bool) -> Path:
    sdk_raw = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk_raw:
        raise ValueError("Установите переменную ANDROID_HOME или ANDROID_SDK_ROOT")
    sdk = Path(sdk_raw).resolve()
    android_jar = stage_assets.find_android_jar(sdk)
    aapt = stage_assets.find_build_tool(sdk, "aapt")
    zipalign = stage_assets.find_build_tool(sdk, "zipalign")
    apksigner = stage_assets.find_build_tool(sdk, "apksigner")
    keytool = find_keytool()

    with tempfile.TemporaryDirectory(prefix="cb4-apk-") as tmp:
        work = Path(tmp)
        staging = work / "staging"
        staging.mkdir(parents=True)

        if include_native:
            stage_assets.stage_assets(ROOT / "assets", staging / "assets")
            ndk_raw = os.environ.get("ANDROID_NDK_ROOT") or os.environ.get("NDK_ROOT") or os.environ.get("ANDROID_NDK")
            if not ndk_raw:
                raise ValueError("Для --with-native необходим ANDROID_NDK_ROOT")
            build_native_libs(Path(ndk_raw).resolve(), staging)
        else:
            stage_ui_assets(ROOT / "assets" / "textures", ROOT / "assets" / "fonts", staging / "assets")

        dex = stage_assets.build_android_activity(ROOT / "platform" / "android" / "java", staging)
        if not dex or not dex.is_file():
            raise ValueError("classes.dex не был собран")

        unsigned_apk = work / "unsigned.apk"
        aligned_apk = work / "aligned.apk"
        keystore = work / "debug.keystore"

        subprocess.run(
            [
                str(aapt), "package", "-f",
                "-M", str(ROOT / "platform" / "android" / "AndroidManifest.xml"),
                "-S", str(ROOT / "platform" / "android" / "res"),
                "-I", str(android_jar),
                "-F", str(unsigned_apk),
                str(staging),
            ],
            check=True,
        )
        subprocess.run([str(zipalign), "-f", "4", str(unsigned_apk), str(aligned_apk)], check=True)
        subprocess.run(
            [
                keytool, "-genkeypair",
                "-keystore", str(keystore), "-storetype", "PKCS12",
                "-storepass", "android", "-alias", "androiddebugkey", "-keypass", "android",
                "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000",
                "-dname", "CN=Android Debug,O=Android,C=US",
            ],
            check=True,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )

        output_apk = output_apk.resolve()
        output_apk.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            [
                str(apksigner), "sign",
                "--v4-signing-enabled", "false",
                "--ks", str(keystore), "--ks-type", "PKCS12",
                "--ks-pass", "pass:android", "--ks-key-alias", "androiddebugkey", "--key-pass", "pass:android",
                "--out", str(output_apk),
                str(aligned_apk),
            ],
            check=True,
        )
        subprocess.run([str(apksigner), "verify", "--verbose", str(output_apk)], check=True)
    return output_apk


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Собрать APK лаунчера Cubic Battle 4.")
    parser.add_argument("--out", default="CB4-Launcher.apk", help="Путь к выходному APK-файлу")
    parser.add_argument(
        "--with-native",
        action="store_true",
        help="Собрать и упаковать нативную C-игру libcb_game.so вместе с лаунчером",
    )
    args = parser.parse_args(argv)
    try:
        apk = build_apk(Path(args.out), include_native=args.with_native)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        print(f"Ошибка сборки APK: {error}", file=sys.stderr)
        return 1
    mode = "Java Launcher + C Core" if args.with_native else "Java Launcher UI"
    print(f"APK успешно собран ({mode}): {apk} ({apk.stat().st_size} байт)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
