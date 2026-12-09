# GLA native module

This is the first in-game integration slice for GLA. It is a real native
SweetLoader module, not another standalone Android planner APK.

## What this slice does

- Builds `libgla_client_mod.so` for Android `arm64-v8a`.
- Links the existing GLA C++ planning core into the native module.
- Registers a GLA status item with the host's in-game Mod Menu.
- Draws a small green/black diagnostic HUD after the module is enabled.
- Runs a startup smoke test against GLA's existing feet-to-block coordinate
  conversion.

## What it does not claim

This is not the finished GLA client yet. It does not read the live Minecraft
world, player position, hotbar, inventory, chests or entities. It does not
place or break blocks. The HUD explicitly reports that the world feed is not
connected. No Minecraft offsets are guessed and no server-side result is
claimed.

The existing image-to-block planner remains in `../native-core`; this module
links that source into the game-process library. The Java
`.mcstructure`/`.schem` importer remains in the existing Android app until
the host integration layer is ported.

## Build

The CaramelClient host and its nested SweetLoader dependency are pinned as a
Git submodule. From the repository root:

```sh
git submodule update --init --recursive
cmake -S gla-native-mod -B gla-native-mod/build/android-arm64 \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-28 \
  -DSWEETLOADER_ANDROID_ROOT="$PWD/host/caramelclient/app/src/main/cpp/sweetloader"
cmake --build gla-native-mod/build/android-arm64 --target gla_client_mod
```

The output library is written to
`gla-native-mod/build/android-arm64/out/arm64-v8a/libgla_client_mod.so`.

## Next integration gates

1. Build and launch the host with a user-supplied, licensed Bedrock APK.
2. Load this module and confirm that the GLA status panel appears in a real
   world on the Infinix Android 16 device.
3. Port the image importer and planner controls into the GLA host application.
4. Add a version-matched, documented world-data adapter for position, block
   palette, hotbar/inventory and container state before enabling construction.
5. Validate placement behavior in a local test world before considering any
   multiplayer environment.

The host project is an integration base, not the finished GLA branding. The
long-term package remains a GLA-branded Android client; this branch keeps the
host isolated so the existing GLA app and working planners are preserved.
