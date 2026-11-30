package net.p3pp3rf1y.sophisticatedbackpacks.client.init;

import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockModel;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderData;
import net.p3pp3rf1y.sophisticatedcore.renderdata.TankPosition;
import net.p3pp3rf1y.sophisticatedcore.util.WorldHelper;

import java.util.List;
import java.util.Optional;

import static net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks.*;

public class ModBlockColors {
	private ModBlockColors() {
	}

	public static void registerBlockColorHandlers() {
		// the tint indexes of the backpack models: 0 main color, 1 accent color, 2 fluid of the left tank, 3 fluid of the right tank
		BlockColorRegistry.register(List.of(new MainColorTintSource(), new AccentColorTintSource(), new TankFluidTintSource(TankPosition.LEFT),
				new TankFluidTintSource(TankPosition.RIGHT)), BACKPACK.get(), COPPER_BACKPACK.get(), IRON_BACKPACK.get(), GOLD_BACKPACK.get(),
				DIAMOND_BACKPACK.get(), NETHERITE_BACKPACK.get());
	}

	private abstract static class BackpackTintSource implements BlockTintSource {
		@Override
		public int color(BlockState state) {
			return getDefaultColor();
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			return WorldHelper.getBlockEntity(level, pos, BackpackBlockEntity.class).map(this::getColor).orElse(getDefaultColor());
		}

		protected abstract int getColor(BackpackBlockEntity backpackBlockEntity);

		protected abstract int getDefaultColor();
	}

	private static class MainColorTintSource extends BackpackTintSource {
		@Override
		protected int getColor(BackpackBlockEntity backpackBlockEntity) {
			return backpackBlockEntity.getMainColor();
		}

		@Override
		protected int getDefaultColor() {
			return BackpackWrapper.DEFAULT_MAIN_COLOR;
		}
	}

	private static class AccentColorTintSource extends BackpackTintSource {
		@Override
		protected int getColor(BackpackBlockEntity backpackBlockEntity) {
			return backpackBlockEntity.getAccentColor();
		}

		@Override
		protected int getDefaultColor() {
			return BackpackWrapper.DEFAULT_ACCENT_COLOR;
		}
	}

	/** The color of the fluid in a tank (the fluid quads of the model use this tint index, a fluid without tint is white). */
	private static class TankFluidTintSource implements BlockTintSource {
		private final TankPosition tankPosition;

		private TankFluidTintSource(TankPosition tankPosition) {
			this.tankPosition = tankPosition;
		}

		@Override
		public int color(BlockState state) {
			return -1;
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			return WorldHelper.getBlockEntity(level, pos, BackpackBlockEntity.class).map(be -> {
				RenderData.TankRenderData renderData = be.getBackpackWrapper().getRenderDataHandler().getTankRenderData().get(tankPosition);
				if (renderData == null) {
					return -1;
				}
				Optional<FluidStack> fluid = renderData.getFluid();
				return fluid.map(BackpackBlockModel::getFluidTint).orElse(-1);
			}).orElse(-1);
		}

		@Override
		public java.util.Set<net.minecraft.world.level.block.state.properties.Property<?>> relevantProperties() {
			return java.util.Set.of(BackpackBlock.LEFT_TANK, BackpackBlock.RIGHT_TANK);
		}
	}
}
