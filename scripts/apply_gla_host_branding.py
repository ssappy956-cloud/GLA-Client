#!/usr/bin/env python3
"""Apply the GLA Client branding to the pinned CaramelClient Android host."""

from pathlib import Path
import argparse


def replace_once(path: Path, old: str, new: str) -> None:
    data = path.read_text(encoding="utf-8")
    count = data.count(old)
    if count != 1:
        raise SystemExit(
            f"Expected exactly one branding anchor in {path}, found {count}: {old!r}"
        )
    path.write_text(data.replace(old, new, 1), encoding="utf-8")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", type=Path, required=True)
    host = parser.parse_args().host

    strings = host / "app/src/main/res/values/strings.xml"
    replace_once(
        strings,
        '    <!-- Common -->\n',
        '    <!-- Common -->\n    <!-- GLA Client modification: application branding. -->\n',
    )
    replacements = [
        (
            '<string name="app_name" translatable="false">CaramelClient</string>',
            '<string name="app_name" translatable="false">GLA Client</string>',
        ),
        (
            '<string name="copyright">©2024–2026 CaramelClient. Licensed under the Apache License 2.0.</string>',
            '<string name="copyright">GLA Client includes CaramelClient and SweetLoader components, licensed under Apache-2.0. Third-party notices are bundled with the app.</string>',
        ),
        (
            '<string name="about_footer_github" translatable="false">GitHub: https://github.com/ChimeraAnt-DEV/CaramelClient</string>',
            '<string name="about_footer_github" translatable="false">GLA Client: https://github.com/ssappy956-cloud/GLA-Client</string>',
        ),
        (
            '<string name="home_app_title" translatable="false">CaramelClient</string>',
            '<string name="home_app_title" translatable="false">GLA CLIENT</string>',
        ),
        (
            '<string name="home_subtitle">Minecraft: Bedrock Edition launcher</string>',
            '<string name="home_subtitle">Minecraft Bedrock • Native GLA modules</string>',
        ),
    ]
    for old, new in replacements:
        replace_once(strings, old, new)

    manifest = host / "app/src/main/AndroidManifest.xml"
    replace_once(
        manifest,
        '    <application\n',
        '    <!-- GLA Client modification: use the GLA green/black launcher icon. -->\n    <application\n',
    )
    replace_once(
        manifest,
        'android:icon="@mipmap/ic_launcher"',
        'android:icon="@drawable/gla_launcher_icon"',
    )

    icon = host / "app/src/main/res/drawable/gla_launcher_icon.xml"
    icon.parent.mkdir(parents=True, exist_ok=True)
    if icon.exists():
        raise SystemExit(f"Refusing to overwrite an existing host icon: {icon}")
    icon.write_text(
        '''<!-- GLA Client modification: green lightning icon on black background. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
    <path
        android:fillColor="#050907"
        android:pathData="M0,0h48v48h-48z" />
    <path
        android:fillColor="#39FF14"
        android:pathData="M27,3L9,27h13l-2,18L40,18H27l4,-15z" />
</vector>
''',
        encoding="utf-8",
    )


if __name__ == "__main__":
    main()
