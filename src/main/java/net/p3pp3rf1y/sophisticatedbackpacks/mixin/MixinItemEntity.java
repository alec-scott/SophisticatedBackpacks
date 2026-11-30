package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedbackpacks.common.CommonEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge ItemEntityPickupEvent.Pre: fired at the start of the server side pickup, cancelling it leaves the item entity to the handler. */
@Mixin(ItemEntity.class)
public abstract class MixinItemEntity {
	@Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
	private void sophisticatedbackpacks$itemPickupPre(Player player, CallbackInfo ci) {
		if (!player.level().isClientSide() && CommonEventHandler.onItemPickup((ItemEntity) (Object) this, player)) {
			ci.cancel();
		}
	}
}
