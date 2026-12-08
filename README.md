# GLA Client — Standalone Android Alpha

This repository builds an installable Android application with the GLA green/black interface and an offline AutoMapArt planner.

In this alpha:
- Runs as an independent Android app, not a LeviLauncher/Preloader package.
- Imports an image through Android's document picker.
- Resizes it to 1x1, 2x2, or 3x5 map grids (128x128 pixels per map).
- Converts pixels to the current approximate 41-block palette.
- Exports a block-by-block CSV and a materials CSV into Downloads/GLA Client.

Not implemented yet:
This alpha does not inject into, replace, or control Minecraft. AutoBuild placement and live PvP/ESP data require a separate validated in-game runtime bridge. The UNIVERSAL scripting API is a behavior reference, not a library that can be linked directly into a standalone APK. Gayto is being treated as a reference for feature behavior and interface, not as source code. No game-protection patching or anti-cheat bypass is included.

GitHub Actions builds a debug APK on pushes to main and uploads the GLA-Client-Android-APK artifact. A successful APK build does not by itself prove in-game integration.
