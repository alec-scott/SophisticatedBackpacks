package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.p3pp3rf1y.sophisticatedbackpacks.common.CommonEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge FinalizeSpawnEvent and LivingConversionEvent.Pre (Post is Fabric API ServerLivingEntityEvents.MOB_CONVERSION). */
@Mixin(Mob.class)
public abstract class MixinMob {
	private static final String CONVERT_TO = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;"
			+ "Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;";

	@Inject(method = "finalizeSpawn", at = @At("HEAD"))
	private void sophisticatedbackpacks$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason,
			SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
		CommonEventHandler.onFinalizeSpawn((Mob) (Object) this, level, spawnReason);
	}

	@Inject(method = CONVERT_TO, at = @At("HEAD"))
	private <T extends Mob> void sophisticatedbackpacks$convertToPre(EntityType<T> entityType, ConversionParams params, EntitySpawnReason spawnReason,
			ConversionParams.AfterConversion<T> afterConversion, CallbackInfoReturnable<T> cir) {
		CommonEventHandler.onLivingConversionPre((Mob) (Object) this);
	}

}
