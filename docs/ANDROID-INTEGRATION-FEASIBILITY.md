# Android Bedrock integration: feasibility decision

Last reviewed: 2026-12-08

## Decision

Do not claim that the current GLA APK is an in-game Minecraft client. The current APK is an Android ARM64 utility with offline AutoMapArt and AutoBuild planning. It has no live Bedrock runtime bridge.

Do not depend on obtaining the GATYO/Gayto source. The only GATYO artifact currently recorded in the project files is a compiled Minecraft 26.60 APK. Its APK, DEX, and shared libraries are compiled outputs, not the original editable source project.

## Candidate codebases inspected

### Xelo-Client

Repository: https://github.com/Xelo-Client/Xelo-Client

- Public Android Bedrock client code under GPL-3.0.
- Its own README describes an integrated launcher and launcher-based modules.
- Its README marks an in-game mod menu as not implemented.
- Its source has a Preloader git submodule.
- It therefore does not satisfy the current GLA requirement of avoiding a launcher/preloader-based product, and is not a drop-in source for a stand-alone Minecraft APK.

### Selaura

Repository: https://github.com/selauraclient/selaura

- Public Bedrock mod-framework source under GPL-3.0.
- Its README lists Android 9+ ARM64 among intended targets.
- The inspected build files do not provide a complete Android game loader: the root CMake currently selects the generic UNIX path, while the proxy subproject builds Windows-specific source files. The repository also requires CMake 3.28 and C++23.
- It is a possible research/reference codebase for a future port, not an Android-ready drop-in implementation for the current GLA project.

## What is verified in GLA

- AutoMapArt creates an offline block/material plan from an image, with selectable map sizing, exact origin, and rotation.
- AutoBuild imports Sponge .schem v2/v3 and Bedrock .mcstructure, preserves Bedrock block-state data in the parsed model, and creates offline plans.
- The Android ARM64 debug APK compiles.
- The Android JVM parser tests and native C++ host tests passed in the successful CI run for commit 79a9215b7baca2c981f4c16acd4d2561f5e33357; the version-bumped alpha03 build also completed successfully.

## What is not implemented

- Reading the live Bedrock world, player position, entities, inventory, or chests.
- Sending block placements into a live Bedrock session.
- An in-game floating menu or module loader.
- Live ESP, KillAura, AutoTotem, MobAura, Xray, Freecam, or Night Vision.

## Feasible paths

1. Keep GLA as a separate Android app and continue delivering offline AutoMapArt/AutoBuild planning and export. This is the only currently buildable path in this repository.
2. Build supported Bedrock add-ons/scripts for a world or server that the user controls and that permits them. This does not provide arbitrary client-side modules on unrelated public servers.
3. Treat Selaura as a separate Android-port research project. Before calling it a solution, an Android-compatible loader, a version-matched game integration contract, and on-device validation must exist. Do not promise a working in-game client before those are demonstrated.

## Release rule

A successful Android APK build proves only that the Android app and its included native utility library compile. It does not prove Minecraft integration or server compatibility. Any future release must label each feature as implemented, tested, or planned, and must not advertise offline planners as live automation.
