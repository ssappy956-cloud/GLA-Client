# GLA Client build status — 0.2.0-alpha03

## Implemented and included in the Android APK
- Independent Android application shell with the green/black GLA interface.
- AutoMapArt image import, 1x1 / 2x2 / 3x5 map sizing, alpha transparency, approximate block palette, exact X/Y/Z origin, 90-degree rotations, and CSV exports.
- AutoBuild offline structure planner for Sponge .schem v2/v3 and Bedrock .mcstructure NBT files.
- Bedrock block palette identifiers and serialized block-state data are preserved in the parsed model.
- Coordinate/material CSV exports for the AutoBuild plan.
- ARM64 C++ shared library packaged in the APK and loaded through JNI.
- Action to open the Minecraft app already installed on the phone.

## Validation
- Latest Android workflow: SUCCESS at commit 79a9215b7baca2c981f4c16acd4d2561f5e33357.
- Android JVM unit tests: SUCCESS.
- ARM64 Android debug APK build: SUCCESS.
- Native C++ host tests: SUCCESS.
- Artifact: GLA-Client-Android-ARM64, debug build.

## Not implemented — do not treat as working features
- No live bridge to the Bedrock runtime: the app does not read the current world, player coordinates, inventory, chests, or entities.
- AutoMapArt and AutoBuild currently create offline plans/CSVs; they do not place blocks in the world.
- No in-game floating overlay or runtime module loader.
- ESP, KillAura, AutoTotem, MobAura, Xray, Freecam, and Night Vision are not implemented as live game modules.
- No Gayto source code was provided. Its APK/.so/.dex files are compiled binaries and are not equivalent to the original source.
- The UNIVERSAL prompt documents scripts for the UNIVERSAL runtime; it does not contain that runtime for embedding in GLA.

## Technical boundary
The APK is a real, successfully compiled ARM64 Android application, but it is an alpha utility/planner, not yet the complete in-game client originally requested. The next blocking engineering task is a lawful, documented Bedrock integration route compatible with the target game version. Do not claim in-game automation until that bridge exists and is tested on-device.
