# WebDisplays for Minecraft 26.4

WebDisplays lets you build interactive browser screens in Minecraft and share them with other players. This unofficial NeoForge port builds on [BrotherBill’s 1.21.1 fork](https://github.com/brother-bill/webdisplays-mc).

## Installation

Use **Minecraft 26.4**, **Java 25**, and **NeoForge 26.4.0.34-beta**. This build targets 26.4 because that is the Minecraft version supported by the Rinku dependency. Minecraft 26.4.1 is outside the supported range.

1. Place the WebDisplays JAR in the `mods` folder on the client and any dedicated server.
2. On each client, install [Rinku 3.0.6 for NeoForge 26.4](https://modrinth.com/mod/rinku/version/xU4BxeOx). Rinku provides the Chromium browser and replaces the old MCEF dependency. Leave Rinku off dedicated servers.
3. Launch Minecraft. Allow time for Rinku to download its native browser files on first launch.

This is a development build. Back up existing worlds before trying it. Migration of older saves, multiplayer video synchronization, and shader compatibility still need playtesting.

## Building and testing

With JDK 25 installed, run the following from a checkout of this fork.

```sh
./gradlew build
./gradlew runGameTestServer
```

The mod JAR appears in `build/libs/`. The GameTest checks that full and thin screens preserve their settings and upgrades when saved and reloaded. Use `./gradlew runClient` to start a development client with Rinku.

## Credits and license

- **montoyo** created WebDisplays.
- **CinemaMod Group** maintains [the original WebDisplays project](https://github.com/CinemaMod/webdisplays). Contributors include GiantLuigi4, ds58, Mysticpasta1, and WaterPicker.
- **BrotherBill** ported WebDisplays to NeoForge 1.21.1.

This fork is distributed under the [MIT license](LICENSE) and is unaffiliated with the original maintainers. Find the original mod on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/webdisplays) or [Modrinth](https://modrinth.com/mod/webdisplays), and its community on [Discord](https://discord.gg/rNrh5kW8Ty).
