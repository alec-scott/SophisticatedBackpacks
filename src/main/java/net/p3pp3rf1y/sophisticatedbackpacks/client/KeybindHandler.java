package net.p3pp3rf1y.sophisticatedbackpacks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.p3pp3rf1y.sophisticatedcore.port.client.ContextKeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.p3pp3rf1y.sophisticatedcore.port.net.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.IKeyConflictContext;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyConflictContext;
import net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyModifier;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackTranslationHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.network.*;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.util.CapabilityHelper;

import java.util.Map;
import java.util.Optional;

import static net.p3pp3rf1y.sophisticatedcore.port.client.settings.KeyConflictContext.GUI;

public class KeybindHandler {
	private KeybindHandler() {
	}

	private static final int KEY_B = 66;
	private static final int KEY_C = 67;
	private static final int KEY_Z = 90;
	private static final int KEY_X = 88;
	private static final int KEY_UNKNOWN = -1;
	private static final int CHEST_SLOT_INDEX = 38;
	private static final int OFFHAND_SLOT_INDEX = 40;
	private static final KeyMapping.Category SOPHISTICATEDBACKPACKS_CATEGORY = new KeyMapping.Category(SophisticatedBackpacks.getIdentifier("main"));
	public static final ContextKeyMapping BACKPACK_TOGGLE_UPGRADE_5 = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("toggle_upgrade_5"),
			KeyConflictContext.UNIVERSAL, InputConstants.Type.KEYSYM.getOrCreate(KEY_UNKNOWN), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping BACKPACK_TOGGLE_UPGRADE_4 = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("toggle_upgrade_4"),
			KeyConflictContext.UNIVERSAL, InputConstants.Type.KEYSYM.getOrCreate(KEY_UNKNOWN), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping BACKPACK_TOGGLE_UPGRADE_3 = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("toggle_upgrade_3"),
			KeyConflictContext.UNIVERSAL, InputConstants.Type.KEYSYM.getOrCreate(KEY_UNKNOWN), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping BACKPACK_TOGGLE_UPGRADE_2 = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("toggle_upgrade_2"),
			KeyConflictContext.UNIVERSAL, KeyModifier.ALT, InputConstants.Type.KEYSYM.getOrCreate(KEY_X), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping BACKPACK_TOGGLE_UPGRADE_1 = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("toggle_upgrade_1"),
			KeyConflictContext.UNIVERSAL, KeyModifier.ALT, InputConstants.Type.KEYSYM.getOrCreate(KEY_Z), SOPHISTICATEDBACKPACKS_CATEGORY);

	public static final Map<Integer, ContextKeyMapping> UPGRADE_SLOT_TOGGLE_KEYBINDS = Map.of(0, BACKPACK_TOGGLE_UPGRADE_1, 1, BACKPACK_TOGGLE_UPGRADE_2, 2,
			BACKPACK_TOGGLE_UPGRADE_3, 3, BACKPACK_TOGGLE_UPGRADE_4, 4, BACKPACK_TOGGLE_UPGRADE_5);
	public static final ContextKeyMapping TOOL_SWAP_KEYBIND = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("tool_swap"), KeyConflictContext.IN_GAME,
			InputConstants.Type.KEYSYM.getOrCreate(KEY_UNKNOWN), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping INVENTORY_INTERACTION_KEYBIND = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("inventory_interaction"),
			KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM.getOrCreate(KEY_C), SOPHISTICATEDBACKPACKS_CATEGORY);
	public static final ContextKeyMapping BACKPACK_OPEN_KEYBIND = new ContextKeyMapping(BackpackTranslationHelper.INSTANCE.translKeybind("open_backpack"),
			BackpackKeyConflictContext.INSTANCE, InputConstants.Type.KEYSYM.getOrCreate(KEY_B), SOPHISTICATEDBACKPACKS_CATEGORY);

	public static void register() {
		registerKeyMappings();
		// NeoForge registered these at EventPriority.HIGH: the screen events are registered per screen before it is initialized
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenKeyboardEvents.allowKeyPress(screen).register(KeybindHandler::allowGuiKeyPress);
			ScreenMouseEvents.allowMouseClick(screen).register(KeybindHandler::allowGuiMouseKeyPress);
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> handleKeyInputEvent());
	}

	private static void registerKeyMappings() {
		KeyMappingHelper.registerKeyMapping(BACKPACK_OPEN_KEYBIND);
		KeyMappingHelper.registerKeyMapping(INVENTORY_INTERACTION_KEYBIND);
		KeyMappingHelper.registerKeyMapping(TOOL_SWAP_KEYBIND);
		UPGRADE_SLOT_TOGGLE_KEYBINDS.forEach((slot, keybind) -> KeyMappingHelper.registerKeyMapping(keybind));
	}

	/** NeoForge ScreenEvent.KeyPressed.Pre: returns false to cancel (consume) the key press. */
	private static boolean allowGuiKeyPress(Screen screen, KeyEvent event) {
		InputConstants.Key key = InputConstants.getKey(event);
		return !(BACKPACK_OPEN_KEYBIND.isActiveAndMatches(key) && sendBackpackOpenOrCloseMessage());
	}

	/** NeoForge ScreenEvent.MouseButtonPressed.Pre: returns false to cancel (consume) the click. */
	private static boolean allowGuiMouseKeyPress(Screen screen, MouseButtonEvent event) {
		InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(event.button());
		return !(BACKPACK_OPEN_KEYBIND.isActiveAndMatches(input) && sendBackpackOpenOrCloseMessage());
	}

	private static void handleKeyInputEvent() {

		if (BACKPACK_OPEN_KEYBIND.consumeContextClick()) {
			sendBackpackOpenOrCloseMessage();
		} else if (INVENTORY_INTERACTION_KEYBIND.consumeContextClick()) {
			sendInteractWithInventoryMessage();
		} else if (TOOL_SWAP_KEYBIND.consumeContextClick()) {
			sendToolSwapMessage();
		} else {
			for (Map.Entry<Integer, ContextKeyMapping> slotKeybind : UPGRADE_SLOT_TOGGLE_KEYBINDS.entrySet()) {
				if (slotKeybind.getValue().consumeContextClick()) {
					ClientPacketDistributor.sendToServer(new UpgradeTogglePayload(slotKeybind.getKey()));
				}
			}
		}
	}

	private static void sendToolSwapMessage() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.hitResult == null) {
			return;
		}
		if (player.getMainHandItem().getItem() instanceof BackpackItem) {
			player.sendOverlayMessage(Component.translatable("gui.sophisticatedbackpacks.status.unable_to_swap_tool_for_backpack"));
			return;
		}
		HitResult rayTrace = mc.hitResult;
		if (rayTrace.getType() == HitResult.Type.BLOCK) {
			BlockHitResult blockRayTraceResult = (BlockHitResult) rayTrace;
			BlockPos pos = blockRayTraceResult.getBlockPos();
			ClientPacketDistributor.sendToServer(new BlockToolSwapPayload(pos));
		} else if (rayTrace.getType() == HitResult.Type.ENTITY) {
			EntityHitResult entityRayTraceResult = (EntityHitResult) rayTrace;
			ClientPacketDistributor.sendToServer(new EntityToolSwapPayload(entityRayTraceResult.getEntity().getId()));
		}
	}

	private static void sendInteractWithInventoryMessage() {
		Minecraft mc = Minecraft.getInstance();
		HitResult rayTrace = mc.hitResult;
		if (rayTrace == null || rayTrace.getType() != HitResult.Type.BLOCK) {
			return;
		}
		BlockHitResult blockraytraceresult = (BlockHitResult) rayTrace;
		BlockPos pos = blockraytraceresult.getBlockPos();

		if (Boolean.FALSE.equals(CapabilityHelper.getFromItemHandler(mc.level, pos, itemHandler -> true, false))) {
			return;
		}

		ClientPacketDistributor.sendToServer(new InventoryInteractionPayload(pos, blockraytraceresult.getDirection()));
	}

	@SuppressWarnings({"java:S2440"})
	private static boolean sendBackpackOpenOrCloseMessage() {
		if (!GUI.isActive()) {
			ClientPacketDistributor.sendToServer(new BackpackOpenPayload());
			return false;
		}

		Screen screen = Minecraft.getInstance().screen;
		if (screen instanceof AbstractContainerScreen<?> containerScreen) {
			Slot slot = containerScreen.hoveredSlot;

			if (slot != null && slot.container instanceof Inventory) {
				Optional<String> handlerName = getPlayerInventoryHandlerName(slot.getContainerSlot());

				if (handlerName.isPresent() && slot.getItem().getItem() instanceof BackpackItem) {
					ClientPacketDistributor.sendToServer(new BackpackOpenPayload(slot.getContainerSlot(), "", handlerName.get()));
					return true;
				}
			}
			if (screen instanceof BackpackScreen && slot != null && slot.getItem().getItem() instanceof BackpackItem && slot.getItem().getCount() == 1) {
				ClientPacketDistributor.sendToServer(new BackpackOpenPayload(slot.index));
				return true;
			}
		}
		return false;
	}

	private static Optional<String> getPlayerInventoryHandlerName(int slotIndex) {
		if (slotIndex == CHEST_SLOT_INDEX) {
			return Optional.of(PlayerInventoryProvider.ARMOR_INVENTORY);
		} else if (slotIndex == OFFHAND_SLOT_INDEX) {
			return Optional.of(PlayerInventoryProvider.OFFHAND_INVENTORY);
		} else if (slotIndex >= 0 && slotIndex < 36) {
			return Optional.of(PlayerInventoryProvider.MAIN_INVENTORY);
		}

		return Optional.empty();
	}

	private static class BackpackKeyConflictContext implements IKeyConflictContext {
		public static final BackpackKeyConflictContext INSTANCE = new BackpackKeyConflictContext();

		@Override
		public boolean isActive() {
			return !GUI.isActive() || Minecraft.getInstance().screen instanceof AbstractContainerScreen<?>;
		}

		@Override
		public boolean conflicts(IKeyConflictContext other) {
			return this == other;
		}
	}
}
