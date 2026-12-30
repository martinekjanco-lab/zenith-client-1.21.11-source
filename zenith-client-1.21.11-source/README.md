# Zenith Client (Fabric, Minecraft 1.21.11)

## Build the .jar (needed once)
This download is SOURCE CODE. It has not been compiled or run in game yet.

Windows: install Java 21 (adoptium.net, "Temurin 21"), unzip, double-click build.bat.
The first build takes a while. The mod is build/libs/zenith-client-1.0.0.jar (not the -sources one).

No Java: put the unzipped files (including the hidden .github folder) in a GitHub repository,
open the Actions tab, run "Build mod", download the zenith-client artifact.

If the build fails, copy the red error lines and send them back to get them fixed.

## Install
1. Install Fabric Loader for 1.21.11 (fabricmc.net/use).
2. Put in the mods folder: the Zenith jar, Fabric API, and for the big FPS gain Sodium and Lithium (from Modrinth, 1.21.11 versions).

## Use
- Right Shift: mod menu. C (hold): zoom. Type in the menu to search.
- Settings tab: fire height (far left = invisible), FOV, culling distances, FPS preset.
- The FPS preset is applied once on first launch and changes your video settings:
  render distance 8, simulation 5, VSync off, unlimited FPS, no bobbing, clouds or entity shadows, minimal particles.
- Entity culling hides non-player entities beyond 48 blocks, including mobs and item frames. Turn it off or raise it if that bothers you.

## Cape
You see your own cape. Other Zenith users see it if your name is on their list:
in config/zenith.json set "capeUsers": ["Name1","Name2"], or set "capeListUrl" to a raw text file
(one name per line) so everyone gets updates. To give it to all users of your modpack, ship that config.

"discordUrl" in the same file is where the Discord button goes.

Font: Poppins (SIL Open Font License).
