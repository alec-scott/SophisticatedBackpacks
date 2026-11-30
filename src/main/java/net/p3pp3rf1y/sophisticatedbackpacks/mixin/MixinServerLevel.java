package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.common.BackpackEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge EntityTickEvent.Post for server entities and IItemExtension#createEntity (applied when an item entity joins the level). */
@Mixin(ServerLevel.class)
public abstract class MixinServerLevel {
	@Inject(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER))
	private void sophisticatedbackpacks$entityTickPost(Entity entity, CallbackInfo ci) {
		BackpackEvents.ENTITY_TICK_POST.invoker().onTick(entity);
	}

	@Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
	private void sophisticatedbackpacks$customItemEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (entity.getClass() != ItemEntity.class) {
			return;
		}
		ItemStack stack = ((ItemEntity) entity).getItem();
		if (!(stack.getItem() instanceof BackpackItem backpackItem) || !backpackItem.hasCustomEntity(stack)) {
			return;
		}
		ServerLevel level = (ServerLevel) (Object) this;
		Entity newEntity = backpackItem.createEntity(level, entity, stack);
		if (newEntity != null) {
			entity.discard();
			level.getServer().schedule(new TickTask(0, () -> level.addFreshEntity(newEntity)));
			cir.setReturnValue(false);
		}
	}
}
