# GLA native module

This is the first in-game integration slice for GLA. It is a real native
SweetLoader module, not another standalone Android planner APK.

## What this slice does

- Builds `libgla_client_mod.so` for Android `arm64-v8a`.
- Links the existing GLA C++ planning core into the native module.
- Registers a GLA status item with the host's in-game Mod Menu.
- Draws a green/black GLA HUD while the module is enabled.
- Reads the host's fresh local-player position snapshot through a small
  read-only SweetLoader SDK export.
- Runs a startup smoke test against GLA's existing feet-coordinate conversion.

## What it does not claim

This slice reads only the local player's position. It does not read the live
world's block palette, hotbar, inventory, chests or entities. It does not
place or break blocks. The HUD explicitly reports the missing inventory/block
feed and that automatic placement is disabled. No Minecraft offsets are
guessed by the GLA module and no server-side result is claimed.

The existing image-to-block planner remains in `../native-core`; this module
links that source into the game-process library. The Java
`.mcstructure`/`.schem` importer remains in the original Android planner app
until its UI and parser are ported into the host application.

## Build

The CaramelClient host and its nested SweetLoader dependency are pinned as
Git submodules. The build applies the small patch in
`../patches/sweetloader/0001-export-local-player-api.patch` to expose the
existing read-only local-player snapshot functions as a public SDK API.

From the repository root:

```sh
git submodule update --init --recursive
git -C host/caramelclient/app/src/main/cpp/sweetloader apply \
  patches/sweetloader/0001-export-local-player-api.patch
cmake -S gla-native-mod -B gla-native-mod/build/android-arm64 \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-28 \
  -DSWEETLOADER_ANDROID_ROOT="$PWD/host/caramelclient/app/src/main/cpp/sweetloader"
cmake --build gla-native-mod/build/android-arm64 --target gla_client_mod
```

The output library is written to
`gla-native-mod/build/android-arm64/out/arm64-v8a/libgla_client_mod.so`.
The importable development package is `GLA-Client-Native.zip`.

## First on-device test

See [INSTALL.md](INSTALL.md). The first device test proves that the module
loads, appears in the in-game menu, and can read a fresh local-player
coordinate snapshot. It does **not** prove AutoMapArt block placement.

## Next integration gates

1. Load this module in a supported Bedrock host and verify the local-player
   coordinates on the physical Infinix Android 16 device.
2. Port the image picker and planner controls into the GLA host application.
3. Add a version-matched, documented block/inventory adapter before enabling
   construction.
4. Validate placement in a local test world before considering a multiplayer
   environment.

The host project is an integration base, not the finished GLA branding. The
long-term package remains a GLA-branded Android client using the player's own
licensed Minecraft APK.
