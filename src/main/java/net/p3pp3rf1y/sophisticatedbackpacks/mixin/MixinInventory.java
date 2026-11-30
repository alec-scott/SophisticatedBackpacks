package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge IItemExtension#onDroppedByPlayer: a backpack that is open can not be dropped from the selected slot (the item stays where it is). */
@Mixin(Inventory.class)
public abstract class MixinInventory {
	@Shadow
	@Final
	public Player player;

	@Shadow
	public abstract ItemStack getSelectedItem();

	@Inject(method = "removeFromSelected", at = @At("HEAD"), cancellable = true)
	private void sophisticatedbackpacks$onDroppedByPlayer(boolean all, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack selected = getSelectedItem();
		if (selected.getItem() instanceof BackpackItem backpackItem && !backpackItem.onDroppedByPlayer(selected, player)) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
