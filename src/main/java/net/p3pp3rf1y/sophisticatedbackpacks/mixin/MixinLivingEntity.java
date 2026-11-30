package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.common.CommonEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge LivingDropsEvent: after everything the entity drops on death was collected. */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
	@Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
	private void sophisticatedbackpacks$livingDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
		CommonEventHandler.onLivingDrops((LivingEntity) (Object) this, level, source);
	}
}
