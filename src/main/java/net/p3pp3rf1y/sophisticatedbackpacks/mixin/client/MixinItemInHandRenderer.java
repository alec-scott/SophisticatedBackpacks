package net.p3pp3rf1y.sophisticatedbackpacks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge IItemExtension#shouldCauseReequipAnimation of the backpack returns whether the selected slot changed: switching between two backpacks plays
 * the re-equip animation, a change of the contents of the held backpack does not.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class MixinItemInHandRenderer {
	@Shadow
	@org.spongepowered.asm.mixin.Final
	private Minecraft minecraft;

	@Unique
	private int sophisticatedbackpacks$lastSelectedSlot = -1;
	@Unique
	private boolean sophisticatedbackpacks$selectedSlotChanged = false;

	@Inject(method = "tick", at = @At("HEAD"))
	private void sophisticatedbackpacks$trackSelectedSlot(CallbackInfo ci) {
		if (minecraft.player == null) {
			return;
		}
		int selectedSlot = minecraft.player.getInventory().getSelectedSlot();
		sophisticatedbackpacks$selectedSlotChanged = selectedSlot != sophisticatedbackpacks$lastSelectedSlot;
		sophisticatedbackpacks$lastSelectedSlot = selectedSlot;
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;shouldInstantlyReplaceVisibleItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z",
			ordinal = 0))
	private boolean sophisticatedbackpacks$mainHandReplace(ItemInHandRenderer renderer, ItemStack visible, ItemStack current, Operation<Boolean> original) {
		if (current.getItem() instanceof BackpackItem) {
			return !sophisticatedbackpacks$selectedSlotChanged;
		}
		return original.call(renderer, visible, current);
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;shouldInstantlyReplaceVisibleItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z",
			ordinal = 1))
	private boolean sophisticatedbackpacks$offHandReplace(ItemInHandRenderer renderer, ItemStack visible, ItemStack current, Operation<Boolean> original) {
		if (current.getItem() instanceof BackpackItem) {
			return true;
		}
		return original.call(renderer, visible, current);
	}
}
