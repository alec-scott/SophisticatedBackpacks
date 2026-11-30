package net.p3pp3rf1y.sophisticatedbackpacks.common;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.port.net.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.port.event.PortEvents;
import net.p3pp3rf1y.sophisticatedcore.port.server.DeferredServerTasks;
import net.p3pp3rf1y.sophisticatedbackpacks.util.EntityPersistentData;
import net.p3pp3rf1y.sophisticatedcore.port.net.PacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IAttackEntityResponseUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IBlockClickResponseUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.UUIDDeduplicator;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackLinkedStorageEndpointAdapter;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackLinkedStorageResolver;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.LinkedStorageJukeboxPlaybackAnchors;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackTranslationHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.crafting.BackpackUpgradeRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModDataComponents;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModPayloads;
import net.p3pp3rf1y.sophisticatedbackpacks.network.AnotherPlayerBackpackOpenPayload;
import net.p3pp3rf1y.sophisticatedbackpacks.network.BlockPickPayload;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.everlasting.EverlastingBackpackItemEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.MobCatcherHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.linkedstorage.LinkedStorageEndpointStackState;
import net.p3pp3rf1y.sophisticatedcore.linkedstorage.LinkedStorageStackLifecycle;
import net.p3pp3rf1y.sophisticatedcore.network.SyncPlayerSettingsPayload;
import net.p3pp3rf1y.sophisticatedcore.settings.main.PlayerMainSettingsSavedData;
import net.p3pp3rf1y.sophisticatedcore.upgrades.infinity.InfinityUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.JukeboxUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.util.InventoryHelper;
import net.p3pp3rf1y.sophisticatedcore.util.RandHelper;
import net.p3pp3rf1y.sophisticatedcore.util.WorldHelper;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CommonEventHandler {
	public void registerHandlers() {
		ModItems.register();
		ModPayloads.registerPayloads();

		// NeoForge ItemEntityPickupEvent.Pre, FinalizeSpawnEvent, LivingConversionEvent, LivingDropsEvent and EntityMobGriefingEvent have no Fabric API
		// equivalent: see the mixins MixinItemEntity, MixinMob, MixinLivingEntity and MixinCreeper (they call the static on* methods below)
		BackpackEvents.ENTITY_TICK_POST.register(this::onLivingUpdate);
		ServerEntityEvents.ENTITY_UNLOAD.register(this::onEntityLeaveWorld);
		PlayerBlockBreakEvents.BEFORE.register(this::handleBreakBackpackWithInfinityUpgrade);
		AttackBlockCallback.EVENT.register(this::onBlockClick);
		AttackEntityCallback.EVENT.register(this::onAttackEntity);
		UseEntityCallback.EVENT.register(this::interactWithEntity);
		ServerTickEvents.END_LEVEL_TICK.register(this::onWorldTick);
		ServerLevelEvents.LOAD.register((server, level) -> BackpackStorage.onWorldLoad(level));
		ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> sendPlayerSettingsToClient(player));
		ServerLivingEntityEvents.MOB_CONVERSION.register((original, converted, params) -> onLivingConversion(original, converted));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> sendPlayerSettingsToClient(newPlayer));
		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> onPlayerClone(oldPlayer, alive));
		PortEvents.ITEM_CRAFTED.register(this::onBackpackCrafted);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LinkedStorageJukeboxPlaybackAnchors.clear());
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof BackpackBlockEntity backpackBlockEntity) {
				backpackBlockEntity.onLoad();
				// the chunk is still loading here, looking at the neighbouring blocks for a controller could wait for it forever
				DeferredServerTasks.defer(() -> {
					if (!backpackBlockEntity.isRemoved()) {
						backpackBlockEntity.registerWithControllerAfterLoad();
					}
				});
			}
		});
		// NeoForge BlockEntity#onChunkUnloaded: Fabric BLOCK_ENTITY_UNLOAD also fires when a block entity is removed, the chunk unload event is the equivalent
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> chunk.getBlockEntities().values().forEach(blockEntity -> {
			if (blockEntity instanceof BackpackBlockEntity backpackBlockEntity) {
				backpackBlockEntity.onChunkUnloaded();
			}
		}));
		PlayerPickItemEvents.BLOCK.register(this::onPickBlock);
		registerLootInjection();
	}

	// NeoForge InputEvent.InteractionKeyMappingTriggered (pick block) was handled on the client, the pick block packet is handled on the server in Fabric
	private @Nullable ItemStack onPickBlock(ServerPlayer player, BlockPos pos, BlockState state, boolean includeData) {
		if (player.isCreative() || state.isAir()) {
			return null;
		}

		ItemStack result = state.getCloneItemStack(player.level(), pos, true);
		if (result.isEmpty() || player.getInventory().findSlotMatchingItem(result) > -1) {
			return null;
		}

		BlockPickPayload.pickBlock(player, result);
		return null;
	}

	private void onBackpackCrafted(Player player, ItemStack crafting, Container craftMatrix) {
		if (player.level() instanceof ServerLevel serverLevel) {
			if (crafting.has(ModDataComponents.TIER_UPGRADE_OPERATION_ID)) {
				BackpackUpgradeRecipe.completeTierUpgrade(serverLevel, player, crafting, craftMatrix);
			} else {
				BackpackLinkedStorageEndpointAdapter.completePrimaryTierUpgrade(serverLevel, crafting, craftMatrix);
			}
		}
	}

	private static final int BACKPACK_CHECK_COOLDOWN = 40;

	private final Map<Identifier, Long> nextBackpackCheckTime = new HashMap<>();

		private InteractionResult interactWithEntity(Player sourcePlayer, Level level, InteractionHand hand, Entity target, @Nullable EntityHitResult hitResult) {
		// NeoForge fired EntityInteractSpecific only for interactions at a specific position of the entity
		if (hitResult == null) {
			return InteractionResult.PASS;
		}

		if (target instanceof LivingEntity livingEntity && sourcePlayer.isShiftKeyDown()) {
			InteractionResult result = MobCatcherHandler.tryCapture(sourcePlayer, hand, livingEntity);
			if (result != InteractionResult.PASS) {
				return result;
			}
		}

		if (!(target instanceof Player targetPlayer) || !Config.SERVER.allowOpeningOtherPlayerBackpacks.get()) {
			return InteractionResult.PASS;
		}

		Vec3 targetPlayerViewVector = Vec3.directionFromRotation(new Vec2(targetPlayer.getXRot(), targetPlayer.yBodyRot));

		Vec3 hitVector = hitResult.getLocation().subtract(target.position());
		Vec3 vec31 = sourcePlayer.position().vectorTo(targetPlayer.position()).normalize();
		vec31 = new Vec3(vec31.x, 0.0D, vec31.z);
		boolean isPointingAtBody = hitVector.y >= 0.9D && hitVector.y < 1.6D;
		boolean isPointingAtBack = vec31.dot(targetPlayerViewVector) > 0.0D;
		if (!isPointingAtBody || !isPointingAtBack) {
			return InteractionResult.PASS;
		}
		if (targetPlayer.level().isClientSide()) {
			ClientPacketDistributor.sendToServer(new AnotherPlayerBackpackOpenPayload(targetPlayer.getId()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}


	private void onWorldTick(ServerLevel level) {
		Identifier dimensionKey = level.dimension().identifier();
		boolean runSlownessLogic = Config.SERVER.nerfsConfig.tooManyBackpacksSlowness.get();
		boolean runDedupeLogic = !Config.SERVER.tickDedupeLogicDisabled.get();
		if ((!runSlownessLogic && !runDedupeLogic) || nextBackpackCheckTime.getOrDefault(dimensionKey, 0L) > level.getGameTime()) {
			return;
		}
		nextBackpackCheckTime.put(dimensionKey, level.getGameTime() + BACKPACK_CHECK_COOLDOWN);

		Map<UUID, IBackpackWrapper> backpackIds = new HashMap<>();

		level.players().forEach(player -> {
			Set<ItemStack> allBackpacks = new HashSet<>();
			PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handlerName, identifier, slot) -> {
				if (runSlownessLogic) {
					allBackpacks.add(backpack);
				}
				if (runDedupeLogic && LinkedStorageStackLifecycle.classifyEndpoint(backpack) != LinkedStorageEndpointStackState.ENDPOINT) {
					addBackpackIdIfUniqueOrDedupe(backpackIds, BackpackWrapper.fromStackNoUuidCache(backpack));
				}
				return false;
			});
			if (runSlownessLogic) {
				int maxNumberOfBackpacks = Config.SERVER.nerfsConfig.maxNumberOfBackpacks.get();
				if (allBackpacks.size() > maxNumberOfBackpacks) {
					int numberOfSlownessLevels = Math.min(10, (int) Math
							.ceil((allBackpacks.size() - maxNumberOfBackpacks) * Config.SERVER.nerfsConfig.slownessLevelsPerAdditionalBackpack.get()));
					Holder<MobEffect> effect = Config.SERVER.nerfsConfig.getEffect(level.registryAccess());
					player.addEffect(new MobEffectInstance(effect, BACKPACK_CHECK_COOLDOWN * 2, numberOfSlownessLevels - 1, false, false));
				}
			}
		});
	}

	private static void addBackpackIdIfUniqueOrDedupe(Map<UUID, IBackpackWrapper> backpackIds, IBackpackWrapper backpackWrapper) {
		backpackWrapper.getContentsUuid().ifPresent(backpackId -> {
			IBackpackWrapper existingBackpackWrapper = backpackIds.get(backpackId);
			if (existingBackpackWrapper == null || existingBackpackWrapper.getBackpack() == backpackWrapper.getBackpack()) {
				backpackIds.put(backpackId, backpackWrapper);
				return;
			}

			IBackpackWrapper backpackToKeep = UUIDDeduplicator.dedupeBackpackWrappers(existingBackpackWrapper, backpackWrapper);
			backpackIds.put(backpackId, backpackToKeep);
		});
	}

	private void sendPlayerSettingsToClient(Player player) {
		if (player instanceof ServerPlayer serverPlayer) {
			String name = SophisticatedBackpacks.MOD_ID;
			PacketDistributor.sendToPlayer(serverPlayer, new SyncPlayerSettingsPayload(name, PlayerMainSettingsSavedData.get().get(player.getUUID(), name)));
		}
	}

	private void onPlayerClone(ServerPlayer player, boolean alive) {
		if (alive || !(player.level() instanceof ServerLevel level)) {
			return;
		}

		PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryHandlerName, identifier, slot) -> {
			if (LinkedStorageStackLifecycle.classifyEndpoint(backpack) == LinkedStorageEndpointStackState.ENDPOINT) {
				if (LinkedStorageJukeboxPlaybackAnchors.isPlayerAnchor(level, backpack, player.getUUID())) {
					BackpackLinkedStorageResolver.resolvePrimaryCanonicalHost(level, backpack)
							.ifPresent(host -> host.getUpgradeHandler().getTypeWrappers(JukeboxUpgradeItem.TYPE).forEach(jukebox -> jukebox.stop(player)));
					BackpackLinkedStorageResolver.synchronizeRenderProjection(level, backpack);
				}
			} else {
				BackpackWrapper.fromStack(backpack).getUpgradeHandler().getTypeWrappers(JukeboxUpgradeItem.TYPE).forEach(jukebox -> jukebox.stop(player));
			}
			return false;
		});
	}

	private InteractionResult onBlockClick(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
		if (level.isClientSide()) {
			return InteractionResult.PASS;
		}
		PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryHandlerName, identifier, slot) -> {
			IBackpackWrapper wrapper = BackpackLinkedStorageResolver.resolveForGlobalUpgradeProcessing(player.level(), backpack);
			for (IBlockClickResponseUpgrade upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(IBlockClickResponseUpgrade.class)) {
				if (upgrade.onBlockClick(player, pos)) {
					return true;
				}
			}
			return false;
		});
		return InteractionResult.PASS;
	}

	private InteractionResult onAttackEntity(Player player, Level level, InteractionHand hand, Entity target, @Nullable EntityHitResult hitResult) {
		if (level.isClientSide()) {
			return InteractionResult.PASS;
		}
		PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryHandlerName, identifier, slot) -> {
			IBackpackWrapper wrapper = BackpackLinkedStorageResolver.resolveForGlobalUpgradeProcessing(player.level(), backpack);
			for (IAttackEntityResponseUpgrade upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(IAttackEntityResponseUpgrade.class)) {
				if (upgrade.onAttackEntity(player)) {
					return true;
				}
			}
			return false;
		});
		return InteractionResult.PASS;
	}

	public static void onFinalizeSpawn(Mob mob, ServerLevelAccessor level, EntitySpawnReason spawnType) {
		if (mob instanceof Monster monster && monster.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
			EntityBackpackAdditionHandler.handleBackpackAdditionOnSpawn(monster, level, spawnType);
		}
	}

	public static void onLivingDrops(LivingEntity entity, ServerLevel level, DamageSource source) {
		List<ItemEntity> drops = new ArrayList<>();
		EntityBackpackAdditionHandler.handleBackpackDrop(entity, source, drops);
		drops.forEach(level::addFreshEntity);
	}

	public static void onLivingConversionPre(Mob entity) {
		if (entity.level().isClientSide()) {
			return;
		}
		EntityBackpackAdditionHandler.handleLivingConversionPre(entity);
	}

	public static void onLivingConversion(Mob entity, Mob outcome) {
		if (entity.level().isClientSide()) {
			return;
		}
		EntityBackpackAdditionHandler.handleLivingConversion(entity, outcome);
	}

	public static void onCreeperMobGriefing(Creeper creeper) {
		if (creeper.level().isClientSide()) {
			return;
		}
		EntityBackpackAdditionHandler.removeBeneficialEffects(creeper);
	}

	private void onEntityLeaveWorld(Entity entity, ServerLevel level) {
		if (!(entity instanceof Monster monster)) {
			return;
		}
		EntityBackpackAdditionHandler.removeBackpackUuid(monster, level);
	}

	private void onLivingUpdate(Entity entity) {
		if (entity.level().isClientSide()) {
			return;
		}
		EntityBackpackAdditionHandler.onLivingUpdate(entity);
	}

	/** @return true if the pickup of the item entity by the player is handled and vanilla should not continue with it */
	public static boolean onItemPickup(ItemEntity itemEntity, Player player) {
		ItemStack stack = itemEntity.getItem();
		if (stack.isEmpty() || itemEntity.pickupDelay > 0) {
			return false;
		}

		Level level = player.level();
		AtomicInteger remainingCount = new AtomicInteger(stack.getCount());
		try (Transaction tx = Transaction.openRoot()) {
			ItemResource resource = ItemResource.of(stack);
			PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventoryHandlerName, identifier, slot) -> {
				IBackpackWrapper wrapper = BackpackLinkedStorageResolver.resolveForGlobalUpgradeProcessing(level, backpack);
				int pickedUpCount = InventoryHelper.runPickupOnPickupResponseUpgrades(level, wrapper.getUpgradeHandler(), resource, remainingCount.get(), tx);
				remainingCount.addAndGet(-pickedUpCount);
				if (pickedUpCount > 0) {
					playPickupSound(level, player);
					player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), pickedUpCount);
				}
				return remainingCount.get() <= 0;
			}, Config.SERVER.nerfsConfig.onlyWornBackpackTriggersUpgrades.get());
			if (remainingCount.get() < stack.getCount()) {
				tx.commit();
				itemEntity.setItem(resource.toStack(remainingCount.get()));
				// cancelling even when the stack isn't empty at this point to prevent full stack from before pickup to be picked up by player
				return true;
			}
		}
		return false;
	}

	private static void playPickupSound(Level level, Player player) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
				RandHelper.getRandomMinusOneToOne(level.getRandom()) * 1.4F + 2.0F);
	}

	private boolean handleBreakBackpackWithInfinityUpgrade(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
		if (!(state.getBlock() instanceof BackpackBlock)) {
			return true;
		}

		if (WorldHelper.getBlockEntity(level, pos, BackpackBlockEntity.class).map(backpackBlockEntity -> backpackBlockEntity
				.getStorageWrapper().getUpgradeHandler().getTypeWrappers(InfinityUpgradeItem.TYPE).stream().anyMatch(w -> !w.checkPermission(player)))
				.orElse(false)) {
			if (!level.isClientSide()) {
				// the client is notified of the cancelled break by Fabric
				player.sendOverlayMessage(
						BackpackTranslationHelper.INSTANCE.translStatusMessage("infinity_upgrade_only_admin_break").withStyle(ChatFormatting.RED));
			}
			return false;
		}
		return true;
	}

	/**
	 * Replacement of the neoforge:inject_loot global loot modifiers (data/sophisticatedbackpacks/loot_modifiers/chests): the loot of the injected loot
	 * table is added to the drops of the chest loot tables, if enabled in the config.
	 */
	private static void registerLootInjection() {
		LootTableEvents.MODIFY_DROPS.register((lootTable, context, drops) -> {
			ResourceKey<LootTable> key = lootTable.unwrapKey().orElse(null);
			if (key == null || !Boolean.TRUE.equals(Config.COMMON.chestLootEnabled.get())) {
				return;
			}
			ResourceKey<LootTable> injectedTable = LOOT_INJECTIONS.get(key);
			if (injectedTable == null) {
				return;
			}
			context.getResolver().get(injectedTable).ifPresent(
					extraTable -> extraTable.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), drops::add)));
		});
	}

	private static final Map<ResourceKey<LootTable>, ResourceKey<LootTable>> LOOT_INJECTIONS = Stream
			.of(BuiltInLootTables.SIMPLE_DUNGEON, BuiltInLootTables.ABANDONED_MINESHAFT, BuiltInLootTables.DESERT_PYRAMID, BuiltInLootTables.WOODLAND_MANSION,
					BuiltInLootTables.SHIPWRECK_TREASURE, BuiltInLootTables.BASTION_TREASURE, BuiltInLootTables.END_CITY_TREASURE, BuiltInLootTables.NETHER_BRIDGE,
					BuiltInLootTables.SPAWN_BONUS_CHEST)
			.collect(Collectors.toUnmodifiableMap(vanillaTable -> vanillaTable, vanillaTable -> ResourceKey.create(Registries.LOOT_TABLE,
					SophisticatedBackpacks.getIdentifier("inject/" + vanillaTable.identifier().getPath()))));
}
