package net.p3pp3rf1y.sophisticatedbackpacks.client;

import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapes;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTemplateStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.init.BackpackTintSources;
import net.p3pp3rf1y.sophisticatedbackpacks.client.init.ModBlockColors;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockEntityRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackItemModel;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackLayerRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.ClientBackpackContentsTooltip;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.ClientBackpackShapeProvider;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.ClientLinkedStorageTooltip;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.ClientMobCatcherHealthTooltip;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.MobCatcherCaptureEffectRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.BackpackEvents;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedbackpacks.network.RequestPlayerSettingsPayload;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.MobCatcherHealthTooltip;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.api.IUpgradeClientTickHandler;
import net.p3pp3rf1y.sophisticatedcore.client.render.UpgradeClientRegistry;
import net.p3pp3rf1y.sophisticatedcore.linkedstorage.ClientLinkedStorageContents;
import net.p3pp3rf1y.sophisticatedcore.port.net.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.renderdata.IUpgradeClientData;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderDataHandler;
import net.p3pp3rf1y.sophisticatedcore.renderdata.UpgradeClientDataType;
import org.joml.Vector3f;

import static net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems.EVERLASTING_BACKPACK_ITEM_ENTITY;

public class ClientEventHandler {
	private ClientEventHandler() {
	}

	private static final String BACKPACK_REG_NAME = "backpack";
	public static final ModelLayerLocation BACKPACK_LAYER = new ModelLayerLocation(
			Identifier.fromNamespaceAndPath(SophisticatedBackpacks.MOD_ID, BACKPACK_REG_NAME), "main");

	public static void registerHandlers() {
		onModelRegistry();
		registerBackpackItemModels();
		BackpackTintSources.register();
		ModBlockColors.registerBlockColorHandlers();
		registerEntityRenderers();
		registerBackpackLayer();
		registerReloadListener();
		registerTooltipComponents();
		BackpackShapes.setShapeProvider(ClientBackpackShapeProvider.INSTANCE);

		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> onClientWorldLoad(level));
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onPlayerLoggingIn());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onPlayerLoggingOut());
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientEventHandler::submitCustomGeometry);
		BackpackEvents.ENTITY_TICK_POST.register(ClientEventHandler::onEntityTick);
		ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity backpackBlockEntity) {
				backpackBlockEntity.onLoad();
			}
		});
		ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity backpackBlockEntity) {
				backpackBlockEntity.onChunkUnloaded();
			}
		});
	}

	private static void onClientWorldLoad(Level level) {
		ClientBackpackContentsTooltip.onWorldLoad(level);
		BackpackStorage.onClientWorldLoad(level);
		BackpackTemplateStorage.onClientWorldLoad(level);
	}

	private static void registerTooltipComponents() {
		ClientTooltipComponentCallback.EVENT.register(component -> {
			if (component instanceof BackpackItem.BackpackContentsTooltip tooltip) {
				return new ClientBackpackContentsTooltip(tooltip);
			}
			if (component instanceof BackpackItem.LinkedStorageTooltip tooltip) {
				return new ClientLinkedStorageTooltip(tooltip);
			}
			if (component instanceof MobCatcherHealthTooltip tooltip) {
				return new ClientMobCatcherHealthTooltip(tooltip);
			}
			return null;
		});
	}

	private static void registerBackpackItemModels() {
		ItemModels.ID_MAPPER.put(SophisticatedBackpacks.getIdentifier("backpack"), BackpackItemModel.Unbaked.MAP_CODEC);
	}

	private static void onEntityTick(Entity entity) {
		if (!entity.level().isClientSide()) {
			return;
		}
		if (entity instanceof Player player) {
			PlayerInventoryProvider.get().getBackpackFromRendered(player, false).ifPresent(backpackRenderData -> {
				ItemStack backpack = backpackRenderData.getBackpack();
				if (BackpackItem.shouldRenderUpgradeActivity(backpack)) {
					IBackpackWrapper wrapper = BackpackWrapper.fromStackNoCache(backpack);
					clientTickUpgrades(player, wrapper.getRenderDataHandler());
				}
			});
		} else if (entity instanceof LivingEntity livingEntity) {
			ItemStack chestStack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
			if (chestStack.getItem() instanceof BackpackItem && BackpackItem.shouldRenderUpgradeActivity(chestStack)) {
				IBackpackWrapper wrapper = BackpackWrapper.fromStackNoCache(chestStack);
				clientTickUpgrades(livingEntity, wrapper.getRenderDataHandler());
			}
		}
	}

	private static void clientTickUpgrades(LivingEntity livingEntity, RenderDataHandler renderDataHandler) {
		if (Minecraft.getInstance().isPaused() || livingEntity.level().getRandom().nextInt(32) != 0) {
			return;
		}
		renderDataHandler.getUpgradeClientData().forEach((type, data) -> UpgradeClientRegistry.getUpgradeClientTickHandler(type)
				.ifPresent(renderer -> renderUpgrade(renderer, livingEntity, type, data)));
	}

	private static Vector3f getBackpackMiddleFacePoint(LivingEntity livingEntity, Vector3f vector) {
		Vector3f point = new Vector3f(vector);
		boolean isCrouching = livingEntity.isCrouching();
		point.rotate(Axis.XP.rotationDegrees(isCrouching ? 25 : 0));
		point.add(0, 0.8f, isCrouching ? 0.9f : 0.7f);
		point.rotate(Axis.YN.rotationDegrees(livingEntity.yBodyRot - 180));
		point.add(livingEntity.position().toVector3f());
		return point;
	}

	private static <T extends IUpgradeClientData> void renderUpgrade(IUpgradeClientTickHandler<T> renderer, LivingEntity livingEntity,
			UpgradeClientDataType<?> type, IUpgradeClientData data) {
		// noinspection unchecked
		type.cast(data).ifPresent(clientData -> renderer.onClientTick(livingEntity.level(), livingEntity.level().getRandom(),
				vector3d -> getBackpackMiddleFacePoint(livingEntity, vector3d), (T) clientData));
	}

	private static void onPlayerLoggingIn() {
		MobCatcherCaptureEffectRenderer.clear();
		ClientPacketDistributor.sendToServer(new RequestPlayerSettingsPayload());
	}

	private static void onPlayerLoggingOut() {
		MobCatcherCaptureEffectRenderer.clear();
		ClientLinkedStorageContents.clear();
	}

	private static void submitCustomGeometry(LevelRenderContext context) {
		float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
		MobCatcherCaptureEffectRenderer.submit(context.submitNodeCollector(), context.poseStack(), partialTick, context.levelState().cameraRenderState);
	}

	private static void onModelRegistry() {
		CustomUnbakedBlockStateModel.register(BackpackBlockModel.UnbakedBlockStateModel.ID, BackpackBlockModel.UnbakedBlockStateModel.CODEC);
		UnbakedModelDeserializer.register(Identifier.fromNamespaceAndPath(SophisticatedBackpacks.MOD_ID, BACKPACK_REG_NAME), BackpackBlockModel.Loader.INSTANCE);
	}

	private static void registerReloadListener() {
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(SophisticatedBackpacks.getIdentifier("backpack_layer_registration"),
				(ResourceManagerReloadListener) resourceManager -> {
					BackpackShapes.reloadDefaultShapeProvider(resourceManager);
					ClientBackpackShapeProvider.INSTANCE.rebuildShapes();
					BackpackShapes.setShapeProvider(ClientBackpackShapeProvider.INSTANCE);
				});
	}

	private static void registerEntityRenderers() {
		EntityRendererRegistry.register(EVERLASTING_BACKPACK_ITEM_ENTITY.get(), ItemEntityRenderer::new);
		BlockEntityRendererRegistry.register(ModBlocks.BACKPACK_TILE_TYPE.get(), BackpackBlockEntityRenderer::new);
	}

	/**
	 * The backpack layer is added to every living entity renderer, the player ones included (upstream added it to all the player renderers and all the
	 * renderers of the entity renderer dispatcher that are living entity renderers).
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void registerBackpackLayer() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer instanceof RenderLayerParent parent) {
				helper.register((RenderLayer) new BackpackLayerRenderer(parent));
			}
		});
	}
}
