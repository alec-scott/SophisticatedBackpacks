package net.p3pp3rf1y.sophisticatedbackpacks.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.inception.InventoryOrder;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.refill.RefillUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.toolswapper.ToolSwapMode;

import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class ModDataComponents {
	private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE,
			SophisticatedBackpacks.MOD_ID);

	public static final DataComponentType<Identifier> LOOT_TABLE = registerType("loot_table",
			() -> new DataComponentType.Builder<Identifier>().persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).build());

	public static final DataComponentType<Float> LOOT_FACTOR = registerType("loot_factor",
			() -> new DataComponentType.Builder<Float>().persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT).build());

	public static final DataComponentType<Integer> COLUMNS_TAKEN = registerType("columns_taken",
			() -> new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build());

	public static final DataComponentType<Integer> TIER_UPGRADE_SOURCE_COLUMNS = registerType("tier_upgrade_source_columns",
			() -> new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build());
	public static final DataComponentType<Integer> TIER_UPGRADE_SOURCE_INVENTORY_SLOTS = registerType(
			"tier_upgrade_source_inventory_slots",
			() -> new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build());
	public static final DataComponentType<Integer> TIER_UPGRADE_SOURCE_UPGRADE_SLOTS = registerType(
			"tier_upgrade_source_upgrade_slots",
			() -> new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build());

	public static final DataComponentType<UUID> TIER_UPGRADE_OPERATION_ID = registerType("tier_upgrade_operation_id",
			() -> new DataComponentType.Builder<UUID>().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());

	public static final DataComponentType<Boolean> LINKED_MOB_CATCHER = registerType("linked_mob_catcher",
			() -> new DataComponentType.Builder<Boolean>().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	public static final DataComponentType<String> ITEM_NAME = registerType("item_name",
			() -> new DataComponentType.Builder<String>().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

	public static final DataComponentType<Boolean> FILTER_BY_INVENTORY = registerType("filter_by_inventory",
			() -> new DataComponentType.Builder<Boolean>().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	public static final DataComponentType<InventoryOrder> INVENTORY_ORDER = registerType("inventory_order",
			() -> new DataComponentType.Builder<InventoryOrder>().persistent(InventoryOrder.CODEC).networkSynchronized(InventoryOrder.STREAM_CODEC).build());

	public static final DataComponentType<Map<Integer, RefillUpgradeWrapper.TargetSlot>> TARGET_SLOTS = registerType("target_slots",
			() -> new DataComponentType.Builder<Map<Integer, RefillUpgradeWrapper.TargetSlot>>().persistent(RefillUpgradeWrapper.TARGET_SLOTS_CODEC)
					.networkSynchronized(RefillUpgradeWrapper.TARGET_SLOTS_STREAM_CODEC).build());

	public static final DataComponentType<Boolean> SHOULD_SWAP_WEAPON = registerType("should_swap_weapon",
			() -> new DataComponentType.Builder<Boolean>().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	public static final DataComponentType<ToolSwapMode> TOOL_SWAP_MODE = registerType("tool_swap_mode",
			() -> new DataComponentType.Builder<ToolSwapMode>().persistent(ToolSwapMode.CODEC).networkSynchronized(ToolSwapMode.STREAM_CODEC).build());

	public static final DataComponentType<Identifier> TEMPLATE_NAME = registerType("template_location",
			() -> new DataComponentType.Builder<Identifier>().persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC).build());

	private static <T> DataComponentType<T> registerType(String name, Supplier<DataComponentType<T>> factory) {
		return DATA_COMPONENT_TYPES.register(name, factory).get();
	}

	public static void register() {
		// touching this class registers the data component types
	}
}
