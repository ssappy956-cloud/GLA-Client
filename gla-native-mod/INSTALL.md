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

The module should display a green GLA diagnostic HUD that says the AutoMapArt
native planning core is linked. It also explicitly reports that the live
world/inventory feed is not connected and that automatic block placement is
disabled. This proves only that the GLA-owned native module loaded and its
menu/HUD registered; it does not prove AutoMapArt construction works.

## Device/version caveat

The package targets `arm64-v8a` and Android API 28+. The user's Infinix
Android 16 device and exact Bedrock build still need a physical-device
compatibility check. This first module does not install any Minecraft function
hooks, so it does not certify version-specific hook support for other modules.
