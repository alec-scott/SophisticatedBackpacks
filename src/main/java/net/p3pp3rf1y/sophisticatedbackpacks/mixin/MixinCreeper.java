package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.world.entity.monster.Creeper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.CommonEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge EntityMobGriefingEvent: the creeper asks if it may grief at the start of its explosion, before the effect cloud is created. */
@Mixin(Creeper.class)
public abstract class MixinCreeper {
	@Inject(method = "explodeCreeper", at = @At("HEAD"))
	private void sophisticatedbackpacks$mobGriefing(CallbackInfo ci) {
		CommonEventHandler.onCreeperMobGriefing((Creeper) (Object) this);
	}
}
