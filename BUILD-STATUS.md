# GLA Client build status — 0.2.0-alpha02

Implemented:
- Independent Android UI and image import.
- AutoMapArt offline planner with alpha transparency, exact X/Y/Z origin, rotation, palette selection and CSV exports.
- Sponge Schematic v2/v3 NBT importer with dimension/palette/BlockData validation and bounded decompression.
- AutoBuild offline placement/material CSV exports with exact origin and rotation.
- ARM64 C++ shared library built into the APK and loaded through JNI.
- Minecraft package launch action.
- Host-side native C++ unit tests.

Not implemented:
- Reading live Bedrock world/player/inventory state.
- Sending actual placements to the game.
- ESP, KillAura, AutoTotem, MobAura, Xray, Freecam or Night Vision game hooks.
- Reusing Gayto's compiled native modules as source; no Gayto source code has been supplied.

Validation:
- C++ host test workflow passed at commit efbea0c2da27207c3ef198db39b9881dc793b457.
- Android ARM64 build workflow is being validated after adding the NDK/JNI integration.
