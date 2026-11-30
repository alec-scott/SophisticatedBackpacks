package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.everlasting.EverlastingBackpackItemEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.util.IEntityPersistentData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Per entity persistent data (NeoForge's getPersistentData, saved in the "NeoForgeData" tag there) and NeoForge's EntityInvulnerabilityCheckEvent
 * for the everlasting backpack item entity.
 */
@Mixin(Entity.class)
public abstract class MixinEntity implements IEntityPersistentData {
	@Unique
	private static final String SOPHISTICATEDBACKPACKS$PERSISTENT_DATA_KEY = "SophisticatedBackpacksData";
	@Unique
	private static final String SOPHISTICATEDBACKPACKS$NEOFORGE_PERSISTENT_DATA_KEY = "NeoForgeData";

	@Unique
	private final CompoundTag sophisticatedbackpacks$persistentData = new CompoundTag();

	@Override
	public CompoundTag sophisticatedbackpacks$getPersistentData() {
		return sophisticatedbackpacks$persistentData;
	}

	@Inject(method = "saveWithoutId", at = @At("TAIL"))
	private void sophisticatedbackpacks$savePersistentData(ValueOutput output, CallbackInfo ci) {
		if (!sophisticatedbackpacks$persistentData.isEmpty()) {
			output.store(SOPHISTICATEDBACKPACKS$PERSISTENT_DATA_KEY, CompoundTag.CODEC, sophisticatedbackpacks$persistentData);
		}
	}

	@Inject(method = "load", at = @At("TAIL"))
	private void sophisticatedbackpacks$loadPersistentData(ValueInput input, CallbackInfo ci) {
		// worlds that were played on NeoForge keep the data in the NeoForge persistent data tag
		input.read(SOPHISTICATEDBACKPACKS$NEOFORGE_PERSISTENT_DATA_KEY, CompoundTag.CODEC).ifPresent(sophisticatedbackpacks$persistentData::merge);
		input.read(SOPHISTICATEDBACKPACKS$PERSISTENT_DATA_KEY, CompoundTag.CODEC).ifPresent(sophisticatedbackpacks$persistentData::merge);
	}

	@Inject(method = "isInvulnerableToBase", at = @At("RETURN"), cancellable = true)
	private void sophisticatedbackpacks$everlastingInvulnerability(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof EverlastingBackpackItemEntity) {
			cir.setReturnValue(true);
		}
	}
}
