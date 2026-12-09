# Installing the GLA native development module

This package is a native ARM64 module for the CaramelClient/SweetLoader
development host. It is **not** a standalone Minecraft APK and cannot be
installed directly into the Play Store Minecraft app.

## Import for the first integration test

1. Install a compatible CaramelClient build on the Android device.
2. Import your own licensed Bedrock APK into the host's Library. The Play
   Store-installed package itself is not importable by this host; a separate
   authentic APK file is needed.
3. Select the imported game version and open its Mods section.
4. Import `GLA-Client-Native.zip` as a native mod package and enable
   **GLA Client Native**.
5. Launch a world and open the in-game Mod Menu. Look for **GLA Client Status**.

## Expected first-test result

The module should display a green GLA diagnostic HUD. When the local-player
feed is available it shows the current X/Y/Z position. When no fresh snapshot
is available it says so instead of inventing coordinates. It also explicitly
reports that the inventory/block feed is not connected and that automatic
block placement is disabled.

This proves only that the GLA-owned native module loaded, its menu/HUD
registered and the local position feed returned a fresh snapshot. It does not
prove AutoMapArt construction works.

## Device/version caveat

The package targets `arm64-v8a` and Android API 28+. The user's Infinix
Android 16 device and exact Bedrock build still need a physical-device
compatibility check. The local-player feed is an existing host feature; the
new patch only exposes its read-only API to external native modules.
