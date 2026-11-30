package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;

public interface IItemResourceHandlerInteractionUpgrade {
	void onHandlerInteract(ResourceHandler<ItemResource> itemResourceHandler, Player player);
}
