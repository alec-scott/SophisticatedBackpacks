package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge IBlockExtension#canEntityDestroy: the ender dragon can not destroy a backpack with the everlasting upgrade. */
@Mixin(EnderDragon.class)
public abstract class MixinEnderDragon {
	@WrapOperation(method = "checkWalls", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 1))
	private boolean sophisticatedbackpacks$canEntityDestroy(BlockState state, TagKey<Block> tag, Operation<Boolean> original,
			@Local(argsOnly = true) ServerLevel level, @Local BlockPos pos) {
		if (state.getBlock() instanceof BackpackBlock && BackpackBlock.hasEverlastingUpgrade(level, pos)) {
			// reported as dragon immune: such blocks are not destroyed
			return true;
		}
		return original.call(state, tag);
	}
}
