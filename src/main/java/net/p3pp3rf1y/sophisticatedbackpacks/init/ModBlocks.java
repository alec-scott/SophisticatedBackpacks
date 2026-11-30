package net.p3pp3rf1y.sophisticatedbackpacks.init;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedcore.port.capabilities.Capabilities;
import net.p3pp3rf1y.sophisticatedcore.port.capabilities.RegisterCapabilitiesEvent;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SophisticatedBackpacks.MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			SophisticatedBackpacks.MOD_ID);

	private ModBlocks() {
	}

	public static final Supplier<BackpackBlock> BACKPACK = BLOCKS.registerBlock("backpack", BackpackBlock::new);
	public static final Supplier<BackpackBlock> COPPER_BACKPACK = BLOCKS.registerBlock("copper_backpack", BackpackBlock::new);
	public static final Supplier<BackpackBlock> IRON_BACKPACK = BLOCKS.registerBlock("iron_backpack", BackpackBlock::new);
	public static final Supplier<BackpackBlock> GOLD_BACKPACK = BLOCKS.registerBlock("gold_backpack", BackpackBlock::new);
	public static final Supplier<BackpackBlock> DIAMOND_BACKPACK = BLOCKS.registerBlock("diamond_backpack", BackpackBlock::new);
	public static final Supplier<BackpackBlock> NETHERITE_BACKPACK = BLOCKS.registerBlock("netherite_backpack",
			properties -> new BackpackBlock(1200, properties));

	@SuppressWarnings("ConstantConditions") // no datafixer type needed
	public static final Supplier<BlockEntityType<BackpackBlockEntity>> BACKPACK_TILE_TYPE = BLOCK_ENTITY_TYPES.register("backpack",
			() -> FabricBlockEntityTypeBuilder.<BackpackBlockEntity>create(BackpackBlockEntity::new, BACKPACK.get(), COPPER_BACKPACK.get(), IRON_BACKPACK.get(),
					GOLD_BACKPACK.get(), DIAMOND_BACKPACK.get(), NETHERITE_BACKPACK.get()).build());

	public static void register() {
		// touching this class registers the blocks and the block entity type
		// NeoForge registered this at EventPriority.LOWEST: run after the other (default phase) interaction handlers
		Identifier lastPhase = SophisticatedBackpacks.getIdentifier("last");
		UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, lastPhase);
		UseBlockCallback.EVENT.register(lastPhase, BackpackBlock::playerInteract);
		registerCapabilities();
	}

	private static void registerCapabilities() {
		RegisterCapabilitiesEvent event = new RegisterCapabilitiesEvent();
		event.registerBlockEntity(Capabilities.Item.BLOCK, BACKPACK_TILE_TYPE.get(), BackpackBlockEntity::getExternalItemHandler);
		event.registerBlockEntity(Capabilities.Fluid.BLOCK, BACKPACK_TILE_TYPE.get(), BackpackBlockEntity::getExternalFluidHandler);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, BACKPACK_TILE_TYPE.get(), BackpackBlockEntity::getExternalEnergyHandler);
	}
}
