# Sophisticated Backpacks: Fabric 26.1.2 port

Unofficial port of Sophisticated Backpacks (P3pp3rF1y) to Fabric on Minecraft 26.1.2. It starts from upstream's NeoForge
`26.1` branch (release 3.26.23, commit `3bb4f322`) and lives on branch `26.1-fabric`.

Sophisticated Core, Sophisticated Backpacks and Sophisticated Backpacks Create Integration are All Rights Reserved.
The author gave permission for this port to be published on GitHub for a private modpack launcher only. Do not
publish it anywhere else (no Modrinth or CurseForge) and do not share it beyond that.

Port order: Sophisticated Core, then Sophisticated Backpacks (`Documents/git/SophisticatedBackpacks`), then the
Create integration (`Documents/git/SophisticatedBackpacksCreateIntegration`). Core is published to maven local
(`./gradlew publishToMavenLocal`) for the other two; so is this mod.

## Build

- Loom 1.17.20 (non-remapping), Gradle 9.5.1, Java 25, Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2.
- Config: Forge Config API Port 26.1.5 (same `ModConfigSpec`, same TOML files). Sophisticated Core from maven local.
- Version: `<upstream>+mc26.1.2-fabric.<port build>` (`upstream_version`, `port_build` in `gradle.properties`).
- Datagen is not run; the committed `src/generated/resources` are used. Only the providers and `DataGenerators` of the
  `data` package are excluded from compile (`CopyBackpackDataFunction` and `BackpackLootEnabledCondition` are runtime classes).
- `src/test` (upstream JUnit/Mockito tests against NeoForge types) is kept but not compiled or run.
- Optional compile only dependencies: JEI 29.47.0.109, REI 26.1.819, Trinkets Updated 4.0.1+26.1 (also in the dev runtime),
  Trash Slot, Universal Sawmill 26.1.2-1.9.4 + Moonlight 4.4.2 (also in the dev runtime).
- `./gradlew runServer` boots a dev server (`run/server`, `eula=true`); stop it with `stop` on stdin.
- No NeoForge named default methods are injected into vanilla classes (other mods inject the same signatures):
  entity persistent data uses `sophisticatedbackpacks$getPersistentData` through `EntityPersistentData.get(entity)`.

## NeoForge to Fabric

Uses Sophisticated Core's NeoForge-shaped layer (`net.p3pp3rf1y.sophisticatedcore.port`, see its PORTING-26.1.md).

| NeoForge | Fabric port |
|---|---|
| `@Mod` constructor (`IEventBus`, `Dist`, `ModContainer`), `FMLCommonSetupEvent`, `FMLClientSetupEvent` | `SophisticatedBackpacks` (`ModInitializer`) and `SophisticatedBackpacksClient` (`ClientModInitializer`), same order; the enqueued work runs at the end of `onInitialize` |
| `ModContainer#registerConfig`, `IConfigScreenFactory`, `ModConfigEvent.Loading/Reloading` | `ConfigRegistry`, `ConfigScreenFactoryRegistry` (skipped with `configured`, as upstream), `ModConfigEvents` of Forge Config API Port |
| `DeferredRegister`, `DeferredHolder`, `DeferredRegister.Entities`, `getEntries` | `port.registry` (eager). `ModItems`, `ModBlocks`, `ModDataComponents` register when the class loads (items load the blocks first). Core gained `DeferredRegister.Entities` and `getEntries` |
| Data component fields `Supplier<DataComponentType>` | plain `DataComponentType` fields, `.get()` removed |
| `IMenuTypeExtension.create`, `player.openMenu(provider, buffer)` | `PortMenus.create` / `PortMenus.openMenu` |
| `RegisterPayloadHandlersEvent` / `PayloadRegistrar` | `port.net.PayloadRegistrar` (same payload ids and codecs) |
| `RegisterCapabilitiesEvent` (`Capabilities.Item/Fluid/Energy.BLOCK`, `.ITEM`), `getCapability` calls | `port.capabilities` (same types); block entities are registered with `ItemStorage.SIDED`, `FluidStorage.SIDED`, `EnergyStorage.SIDED` through it (see Ender Quarry) |
| `RegisterCommandsEvent`, command argument type registry | `CommandRegistrationCallback`, `ArgumentTypeRegistry` |
| `AddServerReloadListenersEvent`, `ContextAwareReloadListener#getRegistryLookup` | `ResourceLoader#registerReloadListener`; the template loader implements `PreparableReloadListener` with the registry lookup of the shared state |
| `LevelEvent.Load`, `LevelTickEvent.Post`, `ServerStoppedEvent` | `ServerLevelEvents.LOAD`, `ServerTickEvents.END_LEVEL_TICK`, `ServerLifecycleEvents.SERVER_STOPPED`; client `ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE` |
| `PlayerEvent.PlayerChangedDimensionEvent`, `PlayerRespawnEvent`, `Clone` | `ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL`, `ServerPlayerEvents.AFTER_RESPAWN`, `COPY_FROM` |
| `PlayerEvent.ItemCraftedEvent` | `PortEvents.ITEM_CRAFTED` (Core `MixinResultSlot`, which was missing from Core's mixin config and is listed now) |
| `PlayerInteractEvent.RightClickBlock` (LOWEST) | `UseBlockCallback` in a phase after the default phase |
| `PlayerInteractEvent.EntityInteractSpecific`, `LeftClickBlock`, `AttackEntityEvent` | `UseEntityCallback` (only with a hit result, like the specific interaction), `AttackBlockCallback`, `AttackEntityCallback` |
| `BreakBlockEvent` (cancel and notify the client) | `PlayerBlockBreakEvents.BEFORE` (Fabric resyncs the client) |
| `InputEvent.InteractionKeyMappingTriggered` (pick block, client) | `PlayerPickItemEvents.BLOCK` on the server (the pick block packet), runs the same upgrades through `BlockPickPayload.pickBlock`; the payload stays registered |
| `ItemEntityPickupEvent.Pre` | `MixinItemEntity` (head of `ItemEntity#playerTouch`, cancels the vanilla pickup when the backpack upgrades took the items) |
| `FinalizeSpawnEvent` | `MixinMob` (head of `Mob#finalizeSpawn`) |
| `LivingConversionEvent.Pre` / `Post` | `MixinMob` (head of `Mob#convertTo`) / `ServerLivingEntityEvents.MOB_CONVERSION` |
| `LivingDropsEvent` | `MixinLivingEntity` (tail of `dropAllDeathLoot`; the handler adds the backpack drop and the entity is added to the level) |
| `EntityMobGriefingEvent` (creeper) | `MixinCreeper` (head of `Creeper#explodeCreeper`, before the lingering cloud) |
| `EntityLeaveLevelEvent` | `ServerEntityEvents.ENTITY_UNLOAD` |
| `EntityTickEvent.Post` | `BackpackEvents.ENTITY_TICK_POST`, fired by `MixinServerLevel` / `client.MixinClientLevel` after `Entity#tick` in `tickNonPassenger` |
| `EntityInvulnerabilityCheckEvent` (everlasting item entity) | `MixinEntity` (return of `isInvulnerableToBase`, wins over everything like the event did) |
| `Entity#getPersistentData` (spawned with backpack flags) | `MixinEntity` stores a tag per entity in `SophisticatedBackpacksData` (and reads `NeoForgeData` of NeoForge worlds) |
| `IBlockExtension#getExplosionResistance`, `#canEntityDestroy` (everlasting) | `MixinExplosionDamageCalculator`, `MixinWitherBoss`, `MixinEnderDragon` |
| `IItemExtension#hasCustomEntity` / `createEntity` (everlasting) | `MixinServerLevel` (head of `addFreshEntity`, the new entity is added next tick like upstream) |
| `IItemExtension#onDroppedByPlayer` | `MixinInventory` (`removeFromSelected`) |
| `IItemExtension#getEquipmentSlot` | not needed: the item already carries the `EQUIPPABLE` component |
| `IItemExtension#makesPiglinsNeutral` (gold backpack) | `data/minecraft/tags/item/piglin_safe_armor.json` |
| `IItemExtension#shouldCauseReequipAnimation` | client `MixinItemInHandRenderer` (re-equip animation only when the selected slot changed) |
| `IBlockEntityExtension#onLoad`, `#onChunkUnloaded`, `#onDataPacket`, `invalidateCapabilities` | `BLOCK_ENTITY_LOAD` (the controller registration is deferred to the end of the tick: Fabric fires it while the chunk is loading), `ServerChunkEvents.CHUNK_UNLOAD` (`BLOCK_ENTITY_UNLOAD` also fires on removal), client `MixinClientPacketListener`, nothing (Fabric looks the storage up again on every call) |
| `Tags.EntityTypes.CAPTURING_NOT_SUPPORTED`, `Tags.Items.TOOLS_SHEAR` | `ConventionalEntityTypeTags`, `ConventionalItemTags.SHEAR_TOOLS` |
| `ItemAbilities` (axe strip / scrape / wax off, shovel flatten), `IShearable` | the vanilla tables (`AxeItem.STRIPPABLES`, `WeatheringCopper`, `HoneycombItem`, `ShovelItem.FLATTENABLES`), the `axes` / `shovels` item tags, `Shearable` for entities; blocks: leaves, vines, beehives only (see TODO) |
| `FakePlayer` | Fabric `FakePlayer` |
| `neoforge:inject_loot` global loot modifiers (`data/.../loot_modifiers`) | `LootTableEvents.MODIFY_DROPS`: same nine chest tables, same inject tables, same `chestLootEnabled` config check; the JSON files were removed |
| `neoforge:conditions` with `sophisticatedcore:item_enabled` (150 recipes and advancements) | `fabric:load_conditions` (`condition` instead of `type`), rewritten with sed |
| `neoforge:namespaced_directory` atlas source (`assets/minecraft/atlases/blocks.json`) | removed: the mod has no `textures/entity`, so it loaded nothing |
| `enumextensions.json` (`ItemDisplayContext` worn, id -1, fallback FIXED) | `MixinItemDisplayContext` adds `SOPHISTICATEDBACKPACKS_WORN` after `$VALUES` is assigned (id = next free one, `BY_ID` is a continuous map); the `worn` entry of the model `display` is read by the model loader (vanilla item transforms do not know it) |
| Access transformer | `sophisticatedbackpacks.accesswidener` (`ItemCombinerMenu` methods are `extendable`: they are private in vanilla; new entries for the tool tables, hovered slot, `leftPos/topPos`, item model and tint source id mappers, `CuboidItemModelWrapper` constructor) |
| `RegisterClientTooltipComponentFactoriesEvent` | `ClientTooltipComponentCallback` |
| `RegisterMenuScreensEvent` | `MenuScreens.register` |
| `RegisterKeyMappingsEvent`, `KeyMapping` with conflict context and modifier | `KeyMappingHelper.registerKeyMapping`, Core's `ContextKeyMapping` (new `consumeContextClick`: vanilla counts the clicks regardless of context and modifier) |
| `ScreenEvent.KeyPressed.Pre`, `MouseButtonPressed.Pre`, `ClientTickEvent.Post` | `ScreenKeyboardEvents.allowKeyPress`, `ScreenMouseEvents.allowMouseClick` (per screen), `ClientTickEvents.END_CLIENT_TICK` |
| `RegisterBlockStateModels`, `CustomUnbakedBlockStateModel`, `DynamicBlockStateModel` | Fabric `CustomUnbakedBlockStateModel.register`; `BackpackBlockModel.BlockStateModel` is a vanilla `BlockStateModel` that overrides Fabric's `emitQuads` for the level aware parts (tanks, battery) |
| `ModelEvent.RegisterLoaders` / `UnbakedModelLoader` (`"loader": "sophisticatedbackpacks:backpack"`) | `UnbakedModelDeserializer.register`; Fabric picks both the model deserializer and the custom block state model by the `fabric:type` key, so the generated `models/block/*backpack.json` and `blockstates/*backpack.json` use `fabric:type` in place of NeoForge's `loader` / `type` (edited by hand, as the NeoForge datagen is excluded; with the old keys both loaded as empty vanilla models and the backpacks were invisible); the part models (`block/backpack_*`) are marked as dependencies of the block state model and of the item model (vanilla `UnbakedModel` has no dependency hook) |
| `RegisterItemModelsEvent`, `RegisterColorHandlersEvent.ItemTintSources` / `BlockTintSources` | `ItemModels.ID_MAPPER`, `ItemTintSources.ID_MAPPER` (access widener), `BlockColorRegistry` |
| `QuadBakingVertexConsumer` (fluid and slice quads with vertex colors) | plain `BakedQuad`s. Vanilla baked quads have no vertex colors, so the fluid color is a tint: the fluid quads use tint index 2 (left tank) and 3 (right tank) next to 0 (main) and 1 (accent); the block tint sources and the item model supply the colors (`BackpackBlockModel.getFluidTint`) |
| `RegisterRenderStateModifiersEvent`, `setRenderData` / `getRenderData` | client `MixinLivingEntityRenderer` (tail of `extractRenderState`), Fabric `RenderStateDataKey` |
| `EntityRenderersEvent.RegisterRenderers`, backpack layer added to every renderer by reflection | `EntityRendererRegistry`, `BlockEntityRendererRegistry`, `LivingEntityRenderLayerRegistrationCallback` |
| `AddClientReloadListenersEvent`, `SubmitCustomGeometryEvent`, `ClientPlayerNetworkEvent` | `ResourceLoader` (client resources), `LevelRenderEvents.COLLECT_SUBMITS`, `ClientPlayConnectionEvents` |
| `Slot#getSlotIndex`, `AbstractContainerScreen#getGuiLeft/getGuiTop/getSlotUnderMouse/getMinecraft` | `getContainerSlot`, `leftPos`, `topPos`, `hoveredSlot` (access widener), `Minecraft.getInstance()` |
| `Player#closeContainer` (payload) | `ServerPlayer#closeContainer` |
| `BlockEntityType` constructor with blocks | `FabricBlockEntityTypeBuilder` |
| `SavedDataType` without data fixer | `port.util.SavedDataTypes` |
| `FluidUtil.interactWithFluidHandler`, `triggerSoundAndGameEvent` | added to Core's `port.transfer.fluid.FluidUtil` |
| `ItemResource#is(TagKey)`, `#test` | added to Core's `ItemResource` |

## Ender Quarry (Extra Utilities Reborn)

Requirements and acceptance test: `Documents/git/port-testing/handoff-sophisticated-backpacks-quarry.md`. Extra Utilities Reborn is not changed.

- Every tier of the placed backpack (one block entity type) is registered in `ModBlocks` through
  `RegisterCapabilitiesEvent#registerBlockEntity(Capabilities.Item.BLOCK, ...)`, which publishes it to `ItemStorage.SIDED`
  for all six sides and `null` (the provider is `BackpackBlockEntity#getExternalItemHandler`, which refuses sides that
  are disallowed by the `noConnectionBlocks` config). Fluid and energy are published the same way.
- The storage is Core's `ItemHandlerStorage` (a `SlottedStorage`, empty slots listed) around the backpack's real
  input/output handler, so the filter, void and stack upgrades and the tier slot limits apply. Core's adapter needed no
  change for this.
- Transactions: the handler's journals join the caller's Fabric transaction; callbacks (save, sync) run once at the final commit.

## Compat

Compat code is only reached through `CompatRegistry`'s factory lambdas, so a compat class is never loaded without its mod.
`CompatRegistry.initCompats()` is called again at the end of this mod's `onInitialize` (it skips what Core initialized).

| Upstream compat | Fabric 26.1.2 |
|---|---|
| Curios | replaced by Trinkets Updated 4.0.1+26.1 (`eu.pb4.trinkets`, mod id `trinkets_updated`, provides `trinkets`): `TrinketsCompat` adds all trinket inventories as player inventory handler (rendered by the backpack layer, openable by another player, same flags as Curios). The backpacks are in `data/trinkets/tags/item/chest/back.json` and the player has `chest/back` through `data/trinkets/entities/sophisticatedbackpacks.json`. Dedicated server tested with Trinkets loaded; the slot itself was not tested with a player |
| JEI | ported against JEI 29.47.0.109 (entrypoint `jei_mod_plugin`); compiles, not run in game |
| REI | ported against REI 26.1.819 (`rei_client`, `rei_common` entrypoints, annotations removed); compiles, not run in game |
| Trash Slot | ported (registers the backpack menu type with Core's compat) |
| Sawmill (Universal Sawmill) | ported against 26.1.2-1.9.4 (Core's `compat.sawmill` was excluded because it was not found on Modrinth; it is enabled now, `WoodcuttingEntry` no longer carries the recipe, so the sorted entries are mapped back by id). Dev server boots with Sawmill and Moonlight; the upgrade GUI was not tested |
| Chipped | no Fabric 26.1.2 build (Modrinth lists none up to 1.21.1); commented out upstream as well; package excluded |
| Botania | no Fabric 26.1.2 build (Modrinth lists 1.20.1 at most); only a stub upstream; package excluded |
| Accessories | disabled upstream; `src/disabledcompats` untouched |

## Log

- 2026-11-30: branch created, Gradle build replaced with Loom.
- 2026-11-30: sources converted on Core's port layer. First compile of the unchanged sources: 2,122 errors.
- 2026-11-30: `./gradlew build` succeeds, `publishToMavenLocal` works, `./gradlew runServer` boots (`Done`) with Core,
  Backpacks and Trinkets, and stops cleanly; all common mixins apply (`defaultRequire` 1). The worn `ItemDisplayContext`
  constant was checked on the server (`sophisticatedbackpacks:worn`, id 10).
- 2026-11-30: Ender Quarry acceptance test on `Documents/railways-test-server` (Core, Backpacks, Forge Config API Port, Trinkets
  and Extra Utilities Reborn with the Create mods of the pack). Setup: quarry, creative energy source, backpack placed by a
  dispenser (so the placed block entity has a real backpack), a 5 diamond ore column enclosed in stone. Backpacks with
  upgrades were made with `/sb template dynamic` (`addUpgrade` with the filter / void components).
  1. Empty backpack: after 15 s the backpack held 5 diamonds, 10 cobblestone and 1 andesite, the quarry `Items` was `[]`. PASS.
  2. Full backpack (27 stacks of bedrock): the quarry kept the item (1 cobblestone), the backpack was unchanged, the quarry paused. PASS.
  3. Filter upgrade (allow list, diamond): the backpack held only diamonds, the cobblestone stayed in the quarry which paused. PASS.
  4. Void upgrade (always, allow list, cobblestone): the backpack held only the 5 diamonds, the quarry `Items` was `[]`. PASS.
  5. Hopper under the backpack into a chest: the chest got 5 diamonds and 6 cobblestone. PASS.
  6. Restart: stopped with `stop`, started again, the hopper pulled 5 diamonds, 2 cobblestone and 5 dirt from the saved backpack. PASS.
  7. Logs: no errors or exceptions from either mod in `latest.log` and the console output. PASS.
  The first run exposed a deadlock: Fabric fires `BLOCK_ENTITY_LOAD` while a chunk is loading, and the controller
  registration asked for the neighbouring blocks (the server hung at "Preparing spawn area"). The controller code now
  runs at the end of the tick (Core `DeferredServerTasks`). Core had the same problem for its controller block entities
  and the same unload problem (`BLOCK_ENTITY_UNLOAD` also fires for removed block entities); both are fixed in Core.
- 2026-11-30: chest loot injection checked on the test server (`/loot spawn` of `chests/spawn_bonus_chest` gives a backpack).
- 2026-11-30: server-side checks on the dedicated test server (Core, Backpacks, Create integration, Create Fly, Extra Utilities Reborn,
  Trinkets), no player. Backpacks were made with `/sb template dynamic` (upgrades with their data components in the item
  argument), dropped over a hopper into a dispenser and placed by it.
  - Lava for the Ender Quarry works: backpack with a tank upgrade, a pump upgrade (input, "interact with world") and a pump upgrade
    (output, "interact with fluid handlers") next to a Magma Generator next to an Ender Quarry. The input pump drew lava source
    blocks within 3 blocks into the tank, the output pump moved up to 1000+ mB per pass into the generator's `fluidTank`, the
    generator powered the quarry and a second backpack at the quarry's north side received the 5 diamonds. Another backpack with a
    pump (input, handlers) took lava out of a backpack tank through `FluidStorage.SIDED`.
  - All six tiers place (27, 45, 54, 81, 108, 120 slots; 1, 1, 2, 3, 5, 7 upgrade slots), keep their contents, uuid and upgrades
    when broken and placed again. Placed backpack upgrades checked: magnet, void (filter, always), filter, tank (xp from the
    magnet), battery (charged by a creative energy source), stack upgrade (comparator 7 instead of 14), auto smelting / smoking /
    blasting, advanced compacting, everlasting (survives TNT, the control did not). Hopper, Create chute in and out; recipes
    through a crafter (tier up keeps the uuid and upgrades, dye); mobs with backpacks (finalize spawn, loot tables, jukebox);
    chest loot injection; `/sb` commands; restart persistence; no errors in the logs.
  - Two bugs in Core were found and fixed (recipe cache level on a dedicated server, `StackItemAccess`), see its PORTING-26.1.md.
  - Notes: an Ender Quarry hands items to its neighbours in the order down, up, north, south, west, east, and the Magma Generator
    accepts any item in its slot, so a backpack must not be after the generator in that order. Create funnels did not extract even from
    a vanilla chest on this server, and the Create mechanical pump got no rotation from a creative motor or shaft in any orientation, so
    neither was usable as a test of the backpack. Upgrade count limits (`maxUpgradesPerStorage`) are only enforced by the menu slots.
- Not done: no client was started (never touched by this port). Everything client side compiles but was not run: models
  and the block state model with the tanks and battery, item model and tints, the worn layer, block entity renderer,
  keybinds, tooltips, screens, upgrade tabs, JEI and REI.

## TODO

- [ ] Run a client and test: the backpack block / item model (tints, tanks and battery with fluid colors, display item),
  the worn backpack on players and mobs (the transform for the worn context), key bindings (open, upgrade toggles, tool
  swap, inventory interaction), tooltips (contents, linked storage, mob catcher), the screens and upgrade tabs, the mob
  catcher capture effect, the config screen, Trinkets back slot with a player (equip, keybind open, pickup, rendering),
  JEI and REI, the Sawmill upgrade.
- [ ] Test with Create on a contraption (the Create integration add-on's own feature).
- Approximations (the NeoForge hook does not exist on Fabric, `PORT TODO` in the notes of the code):
  - Tool swapper: `IShearable` is only known for leaves, vines and beehive blocks (NeoForge patched it into more vanilla
    blocks), modded tools are only recognised as axes or shovels through the `axes` / `shovels` item tags.
  - `onDroppedByPlayer` is applied to dropping the selected item (the Q key); NeoForge also called it for the other drop
    paths of the container menu. The backpack slot of an open backpack is not pickable in its own screen anyway.
  - `LivingDropsEvent` and `FinalizeSpawnEvent` are taken at fixed points (tail of `dropAllDeathLoot`, head of
    `Mob#finalizeSpawn`) and cannot be cancelled by other mods; `ItemEntityPickupEvent.Pre` and the others are not
    fired for other mods either.
  - Vanilla block state JSON of the backpacks is still parsed, but resource packs that replace the custom
    `backpack_model_loader` variant type with plain models lose the dynamic parts (tanks, battery).
  - Entity persistent data is stored under its own key; other mods that read `NeoForgeData` do not see it.
- `src/test` needs a Fabric test setup (JUnit and Mockito plus the port layer instead of NeoForge types).
- Datagen (`data` package providers) does not compile on Fabric and is not run; port to `FabricDataGenerator` if needed.
- The Create integration builds against this mod (`./gradlew publishToMavenLocal`).
