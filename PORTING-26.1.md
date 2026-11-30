# Sophisticated Backpacks: Fabric 26.1.2 port

Unofficial port of Sophisticated Backpacks (P3pp3rF1y) to Fabric on Minecraft 26.1.2. It starts from upstream's NeoForge
`26.1` branch (release 3.26.23, commit `3bb4f322`) and lives on branch `26.1-fabric`.

Sophisticated Core, Sophisticated Backpacks and Sophisticated Backpacks Create Integration are All Rights Reserved.
The author gave permission for this port to be published on GitHub for a private modpack launcher only. Do not
publish it anywhere else (no Modrinth or CurseForge) and do not share it beyond that.

Port order: Sophisticated Core, then Sophisticated Backpacks (`Documents/git/SophisticatedBackpacks`), then the
Create integration (`Documents/git/SophisticatedBackpacksCreateIntegration`). Core is published to maven local
(`./gradlew publishToMavenLocal`) for the other two.

## Build

- Loom 1.17.20 (non-remapping), Gradle 9.5.1, Java 25, Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2.
- Config: Forge Config API Port 26.1.5. Sophisticated Core port from maven local.
- Version: `<upstream>+mc26.1.2-fabric.<port build>`.

## NeoForge to Fabric

Uses Sophisticated Core's NeoForge-shaped layer (`net.p3pp3rf1y.sophisticatedcore.port`).

| NeoForge | Fabric port |
|---|---|

## Compat

| Upstream compat | Fabric 26.1.2 |
|---|---|

## Log

- 2026-11-30: branch created, Gradle build replaced with Loom.

## TODO

- [ ] Ender Quarry (Extra Utilities Reborn) compatibility. Requirements and acceptance test are in
  `Documents/git/port-testing/handoff-sophisticated-backpacks-quarry.md`; do not change Extra Utilities Reborn.
  - Register the placed backpack block entity (every tier) with `ItemStorage.SIDED` for all six sides and `null`.
  - Go through the backpack's real inventory handler (filter, void, stack-size upgrades, tier slot limits), using
    Sophisticated Core's slotted Fabric adapter (empty slots listed).
  - Transactions are honest: commit or roll back, with saves and syncs only on the final commit.
  - Hoppers and Create funnels can extract.
  - Pass all seven acceptance checks on the test server: empty, full, filter, void, hopper, restart, clean log.
