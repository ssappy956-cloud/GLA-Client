# GLA Client — integrated Android host

This branch is building the GLA-branded Android application with its native
GLA module bundled inside the APK. On game launch, the selected Bedrock
profile receives the module automatically; the player does not need to
install a separate CaramelClient app and then import the GLA module manually.

The application host is derived from the public CaramelClient/SweetLoader
projects and retains their Apache-2.0 license notices. It does not include or
redistribute the Minecraft game binary. The user must import their own
separately supplied, licensed Minecraft Bedrock APK/XAPK. A Play Store
installation by itself cannot be imported by this host.

## What is currently implemented

- GLA's native arm64-v8a module is compiled against SweetLoader.
- The module is bundled in the Android app assets and installed into each
  selected Bedrock profile's native-mod directory before mod discovery.
- The module appears as **GLA Client Status** in the in-game Mod Menu.
- The module displays the existing read-only local-player position snapshot,
  when that feed is available on the selected game build.
- The existing AutoMapArt planning core is linked into the module.

## Still not implemented

- Live block palette/world reads, hotbar and inventory reads, and chest reads.
- In-world automatic AutoMapArt placement.
- In-world AutoBuild placement from .mcstructure / .schem.
- The remaining PvP/visual modules.
- Physical-device validation on the Infinix HOT 60 Pro / Android 16.

A successful GitHub build proves compilation and packaging only. It does not
prove the host will launch the user's exact Bedrock APK on Android 16, or that
the local-player feed resolves on that game build. The HUD must show live
coordinates in a real world before that part is considered device-verified.
