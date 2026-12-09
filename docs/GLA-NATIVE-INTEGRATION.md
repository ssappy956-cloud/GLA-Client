# GLA native integration track

Date: 2026-12-08

## Working branch

The `integration/sweetloader-native-client` branch adds a pinned CaramelClient
host submodule and the first GLA-owned native module. The existing `main`
branch is preserved.

## Why this route

The old GLA Android app is a useful planner and parser, but it only opens an
already-installed Minecraft app. JNI inside that separate Android process
cannot read live game state. A native mod must be loaded into the Minecraft
process by a host/runtime that actually launches the player's game library.

CaramelClient is the currently selected development host because its public
source includes an Android Bedrock host and a SweetLoader native module runtime.
The CaramelClient source is kept as a pinned submodule so its Apache-2.0 notices
and upstream history are not copied or stripped. Its own SweetLoader and
libHttpClient submodules are resolved recursively.

This is a development bridge, not a claim that the final GLA app is complete.
The target is still a GLA-branded Android client using the player's own
licensed Minecraft APK. The host UI and package identity still need to be
adapted into GLA before a final APK is released.

## Implemented in the first slice

- Native C++ module lifecycle registered through SweetLoader.
- GLA's existing portable planning core is linked into the module library.
- Startup smoke test calls the existing feet-coordinate conversion and checks
  its exact floor semantics.
- Native Mod Menu item and GLA status HUD report the state honestly.

## Not implemented yet

- Porting CaramelClient's Android host into the GLA app as the final product.
- Device-tested launch on Android 16.
- Reading live player/world/entity/inventory/container data.
- Connecting images and schematics to the native in-game module.
- Automated construction or any other live game actions.

## Compatibility and release gates

- The target phone is ARM64, but Android 16 must be tested on the physical
  Infinix HOT 60 Pro.
- CaramelClient accepts user-supplied Bedrock APKs and refuses the Play Store
  app package itself; a separately supplied APK is required by its import flow.
- SweetLoader's native hooks and signature rules are version-specific. This
  first status module installs no Minecraft function hooks. Do not infer
  compatibility for gameplay modules from the fact that the status UI loads.
- The first real-device check is the status panel; only after that should the
  image and schematic workflows be brought into the host UI.

## Licensing

CaramelClient and SweetLoader publish Apache-2.0 licensing. Keep their license
and attribution files from their pinned source trees and include the required
notices in any distributed combined product. This branch references CaramelClient
as a Git submodule rather than rewriting or removing its upstream license.
