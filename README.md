# Item Signs (UNOFFICIAL)

Build with JDK 21 and Gradle 8.14.3 using gradle clean build. Output targets Java 17.

Use an empty run directory only. The server probe edits blocks in a test world. Configure server-ip=127.0.0.1, server-port=0 and level-type=minecraft:flat in run/server.properties and accept the Minecraft EULA before running. Run gradle -b server.gradle clean runServer and then gradle -b server.gradle -PreloadTest runServer for restart checks. Use gradle -b check.gradle clean runClient for the standalone headless renderer test. Check PASS markers and clean build again before release.

The upstream Better Hanging Signs cleanup is opt-in via the server JVM flag -Ditemsigns.migrateBetterHangingSigns=true. It can discard tagged entities. Only evaluate on a disposable copy after backing up your world. Enhanced Block Entities compatibility requests vanilla sign rendering.

Display an item on each blank side of a regular or hanging sign. Right-click with an item to mount it, then right-click that side with an empty hand to remove it. A written face keeps its text. Waxed signs prevent changes.

This is an unofficial Fabric 1.20.1 backport of [Item Signs](https://modrinth.com/mod/item-signs) by Roundaround.

## Installation and saves

Install on both the client and server with Fabric Loader 0.16.14 or newer, Fabric API for 1.20.1 and Java 17 or newer. The server stores the items separately for each dimension. Back up your world first and remove displayed items before uninstalling. This backport does not convert saves between Minecraft versions.

Automatic migration from Better Hanging Signs is disabled by default. The optional migration can remove old datapack entities and is untested. Do not enable it on your original world.

## Alpha test coverage

An isolated dedicated server test checked both faces, hanging signs, custom names, wax and text protection, stack counts, saving and restarting, removal and break drops. A headless client test checked item positions on both faces. Live rendering, multiplayer sessions and third-party compatibility remain untested.

[Upstream source](https://github.com/Roundaround/mc-item-signs/tree/e8e8ca1d7933eb505ff756269773938f27d3446a) by Evan Steinkerchner (Roundaround), copyright 2025, MIT License. Independent port by JustHari01.

AI assisted with the backport, testing and documentation.
