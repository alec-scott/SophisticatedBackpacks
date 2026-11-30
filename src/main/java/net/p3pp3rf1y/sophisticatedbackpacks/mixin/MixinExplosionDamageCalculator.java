package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** NeoForge IBlockExtension#getExplosionResistance (position dependent): backpacks with the everlasting upgrade resist like bedrock. */
@Mixin(ExplosionDamageCalculator.class)
public abstract class MixinExplosionDamageCalculator {
	@Inject(method = "getBlockExplosionResistance", at = @At("RETURN"), cancellable = true)
	private void sophisticatedbackpacks$everlastingResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluidState,
			CallbackInfoReturnable<Optional<Float>> cir) {
		if (state.getBlock() instanceof BackpackBlock && BackpackBlock.hasEverlastingUpgrade(level, pos)) {
			float resistance = BackpackBlock.getEverlastingExplosionResistance();
			cir.setReturnValue(Optional.of(cir.getReturnValue().map(current -> Math.max(current, resistance)).orElse(resistance)));
		}
	}
}
