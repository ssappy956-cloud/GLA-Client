# GLA Client Android test build

The integrated GLA debug APK contains the GLA native module. It is not a
Minecraft game APK: it is the GLA Android host that imports and launches the
separately supplied, licensed Bedrock APK.

## First setup

1. Install the GLA Client APK.
2. Open GLA Client and import a separate, authentic Minecraft Bedrock APK or
   XAPK that you own (ARM64). The Play Store-installed copy alone is not
   importable by this host.
3. Select the imported Bedrock version and launch a world.
4. Open the in-game Mod Menu and look for **GLA Client Status**. The GLA module
   is installed automatically when the profile is prepared.

## Expected first test

The GLA HUD should appear in the world. If the selected Minecraft build has a
working local-player feed, it displays current X/Y/Z coordinates. Otherwise it
reports that the feed is waiting. It also explicitly says that inventory,
block data and automatic placement are not connected yet.

This first test validates the host launch, native module loading, in-game menu
and local coordinate feed only. It does not prove AutoMapArt or AutoBuild
automatic placement.
