package net.p3pp3rf1y.sophisticatedbackpacks.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.p3pp3rf1y.sophisticatedbackpacks.common.BackpackEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge EntityTickEvent.Post for client entities. */
@Mixin(ClientLevel.class)
public abstract class MixinClientLevel {
	@Inject(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER))
	private void sophisticatedbackpacks$entityTickPost(Entity entity, CallbackInfo ci) {
		BackpackEvents.ENTITY_TICK_POST.invoker().onTick(entity);
	}
}
