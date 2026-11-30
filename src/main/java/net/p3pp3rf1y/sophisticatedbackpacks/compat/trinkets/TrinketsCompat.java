package net.p3pp3rf1y.sophisticatedbackpacks.compat.trinkets;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.CompatModIds;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;

import java.util.Collections;
import java.util.Set;
import java.util.function.Function;

/**
 * Trinkets Updated (eu.pb4.trinkets) replaces Curios: the backpacks of all the trinket slots (the back slot, the backpacks are in the
 * trinkets:chest/back item tag) are searched by the upgrades, pickup, keybinds and the rendering as worn backpacks.
 */
public class TrinketsCompat implements ICompat {
	private void addPlayerInventoryHandlers() {
		PlayerInventoryProvider.get().addPlayerInventoryHandler(CompatModIds.TRINKETS, TrinketsCompat::getTrinketSlotIdentifiers,
				(player, identifier) -> getFromTrinketInventory(player, identifier, TrinketInventory::getContainerSize, 0),
				(player, identifier, slot) -> getFromTrinketInventory(player, identifier,
						inventory -> slot < inventory.getContainerSize() ? inventory.getItem(slot) : ItemStack.EMPTY, ItemStack.EMPTY),
				false, true, true, true, TrinketsCompat::isVisible);
	}

	private static Set<String> getTrinketSlotIdentifiers(Player player) {
		TrinketAttachment attachment = TrinketsApi.getAttachment(player);
		return attachment == null ? Collections.emptySet() : attachment.getInventories().keySet();
	}

	public static <T> T getFromTrinketInventory(LivingEntity livingEntity, String identifier, Function<TrinketInventory, T> getFromInventory,
			T defaultValue) {
		TrinketAttachment attachment = TrinketsApi.getAttachment(livingEntity);
		if (attachment == null) {
			return defaultValue;
		}
		TrinketInventory inventory = attachment.getInventories().get(identifier);
		return inventory == null ? defaultValue : getFromInventory.apply(inventory);
	}

	private static boolean isVisible(LivingEntity livingEntity, String identifier, int slot) {
		return getFromTrinketInventory(livingEntity, identifier, inventory -> slot < inventory.getContainerSize() && inventory.isVisible(slot), false);
	}

	@Override
	public void setup() {
		addPlayerInventoryHandlers();
	}
}
