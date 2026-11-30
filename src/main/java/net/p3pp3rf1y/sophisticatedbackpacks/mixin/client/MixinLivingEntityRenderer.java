package net.p3pp3rf1y.sophisticatedbackpacks.mixin.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackLayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge RegisterRenderStateModifiersEvent (registerEntityModifier for LivingEntityRenderer): the backpack render state is added after the vanilla extraction. */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState> {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL"))
	private void sophisticatedbackpacks$extractBackpackRenderState(T entity, S renderState, float partialTick, CallbackInfo ci) {
		BackpackLayerRenderer.RENDER_STATE_MODIFIER.accept(entity, renderState);
	}
}
