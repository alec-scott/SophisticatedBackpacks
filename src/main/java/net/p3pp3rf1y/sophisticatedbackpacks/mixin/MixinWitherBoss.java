package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge IBlockExtension#canEntityDestroy: the wither can not destroy a backpack with the everlasting upgrade. */
@Mixin(WitherBoss.class)
public abstract class MixinWitherBoss {
	@WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean sophisticatedbackpacks$canEntityDestroy(BlockState state, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level,
			@Local BlockPos pos) {
		if (state.getBlock() instanceof BackpackBlock && BackpackBlock.hasEverlastingUpgrade(level, pos)) {
			return false;
		}
		return original.call(state);
	}
}
