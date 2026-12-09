# GLA architecture decision — Bedrock host, ImGui overlay and native modules

Date: 2026-12-08

## Decision

Stop treating the existing GLA Android planner as a path to the finished in-game client. Keep its AutoMapArt/AutoBuild algorithms and parser work as reusable modules, but use a proven Android Bedrock host and native module runtime as the integration base.

The strongest inspected candidate is **CaramelClient + SweetLoader**:
- CaramelClient is an Android application that imports and launches a user-supplied, licensed Bedrock APK.
- Its in-game module menu is rendered natively with Dear ImGui in the game's rendering context.
- SweetLoader provides a native C++ module lifecycle, input callbacks, Mod Menu API and hook/patch/signature facilities.
- Both repositories publish Apache-2.0 licenses. Preserve their LICENSE and NOTICE/attribution requirements for any reuse.
- This is not a standalone Minecraft redistribution. The final GLA package would still require the player's own Minecraft APK.

## GATYO developer clarification

The GATYO developer described its floating window as an ImGui overlay and its modules as hooks into Minecraft functions inside the APK.

This confirms the general architecture: **the Minecraft engine source is not required** to make this class of client. A modding layer can load native code into the game process and render UI through the game's render path. The official Minecraft binary remains proprietary and supplied by the player.

The reply does not provide GATYO source, signatures, module code, exact game build support, or proof that every module works on every server. It should be treated as architectural confirmation, not as a ready-made implementation.

## Version scope

The inspected CaramelClient documentation says its shipped signature-rule set tops out at Bedrock **1.26.66.01**. It explicitly does not claim native menu/HUD hook-rule coverage for 1.26.70. The overlay shell can be independent of some byte-pattern rules, but individual modules must stay disabled until the required game data/hook is proven for that build.

For a first integration proof, pin one exact supported ARM64 Bedrock build and test it on-device. Add 1.26.70 only after deriving and validating its rules with legitimate owned game files and device tests. Do not widen version ranges or guess offsets.

The user's Infinix HOT 60 Pro runs Android 16. CaramelClient documents Android 9+ / arm64-v8a, but its published status matrix has explicit device validation only through Android 15; Android 16 therefore requires a real-device check.

## GLA feature migration

1. **Host proof:** launch the player's licensed Bedrock APK through the host, reach a world/server, and display the native ImGui GLA-styled menu.
2. **First module proof:** ship one harmless client-side HUD/visual module through the native SDK and confirm it renders in a local world and on a permitted server.
3. **World data:** add only documented, version-validated feeds for local-player state and required world/block/inventory data. Current Caramel documentation marks several entity/block/inventory feeds as unavailable; do not pretend they already exist.
4. **AutoMapArt:** reuse GLA's image-to-block palette, transparency, exact-origin, rotation and material planner. Integrate with a tested world/block/inventory feed and game-approved placement path. Until this is proven, call it a planner, not automatic in-world construction.
5. **AutoBuild:** reuse the existing .mcstructure/.schem parsers and coordinate planner. Add live construction only after block, inventory, placement and server response are demonstrably available.
6. **Other modules:** classify by route: client HUD/visual, local input, engine feed, or server-authoritative. Do not expose a switch for a module whose required feed is absent. Do not implement anti-cheat evasion or claim server-side effects that the server controls.

## Important server boundary

A client-side overlay can draw while connected to a multiplayer server because it is part of the player's client. That does not mean the server accepts every action. The server remains authoritative for block placement, inventory changes, combat results and other gameplay outcomes. Server rules may prohibit automation or unfair advantages. Do not promise that any module works on every server.

## Release gate — no more placeholder APKs

Do not create another GLA APK merely because Gradle/CMake passes. A release candidate must demonstrate, on an actual supported Android device:
- the actual Bedrock game starts;
- the native ImGui menu appears inside the game;
- at least one GLA-owned module produces a real, observable in-game effect;
- the exact game build and test environment are recorded;
- no planned or unavailable module is presented as functional.

## Source projects

- CaramelClient: https://github.com/ChimeraAnt-DEV/CaramelClient
- SweetLoader: https://github.com/ChimeraAnt-DEV/SweetLoader
- GLA source: https://github.com/ssappy956-cloud/GLA-Client
- GLA offline planners and parsers remain in this repository; they are not discarded.
