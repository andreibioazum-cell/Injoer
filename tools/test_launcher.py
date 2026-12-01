#!/usr/bin/env python3
"""Проверяет Java-классы Android-лаунчера и совместимость с settings.dat / progress.dat."""

from __future__ import annotations

import os
import shutil
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def find_java_tool(name: str) -> str | None:
    found = shutil.which(name)
    if found:
        return found
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / name
        if candidate.is_file():
            return str(candidate)
    return None


def check_launcher_sources() -> None:
    java_dir = ROOT / "platform" / "android" / "java" / "com" / "cb4"
    expected = (
        "LauncherActivity.java",
        "LauncherConfig.java",
        "LauncherHubPages.java",
        "LauncherLocale.java",
        "LauncherSettingsPages.java",
        "LauncherUi.java",
        "GameActivity.java",
        "PresenceJobService.java",
    )
    for name in expected:
        assert (java_dir / name).is_file(), f"Отсутствует файл лаунчера: {name}"

    manifest = (ROOT / "platform" / "android" / "AndroidManifest.xml").read_text(encoding="utf-8")
    assert 'android:name="com.cb4.LauncherActivity"' in manifest
    assert 'android:name="com.cb4.GameActivity"' in manifest
    assert 'android:value="cb_game"' in manifest


def check_settings_format_parity() -> None:
    cfg_java = (ROOT / "platform" / "android" / "java" / "com" / "cb4" / "LauncherConfig.java").read_text(
        encoding="utf-8"
    )
    for key in ("lang ", "hitboxes ", "musicvol ", "winter ", "showfps ", "legal "):
        assert f'"{key}"' in cfg_java, f"Ключ {key!r} должен записываться в settings.dat"


def check_javac_if_sdk_present() -> None:
    sdk_raw = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    javac = find_java_tool("javac")
    if not sdk_raw or not javac:
        return
    import sys
    sys.path.insert(0, str(ROOT))
    import stage_assets  # noqa: E402

    android_jar = stage_assets.find_android_jar(Path(sdk_raw))
    sources = sorted((ROOT / "platform" / "android" / "java").rglob("*.java"))
    with tempfile.TemporaryDirectory(prefix="cb4-javac-") as tmp:
        subprocess.run(
            [
                javac, "-source", "8", "-target", "8",
                "-bootclasspath", str(android_jar),
                "-d", tmp,
                *(str(p) for p in sources),
            ],
            check=True,
        )


def main() -> int:
    check_launcher_sources()
    check_settings_format_parity()
    check_javac_if_sdk_present()
    print("Android Java-лаунчер: структура и формат настроек в норме")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
