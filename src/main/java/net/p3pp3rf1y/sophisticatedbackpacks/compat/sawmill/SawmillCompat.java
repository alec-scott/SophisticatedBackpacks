package net.p3pp3rf1y.sophisticatedbackpacks.compat.sawmill;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;
import net.p3pp3rf1y.sophisticatedcore.compat.sawmill.SawmillUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.compat.sawmill.SawmillUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredHolder;

public class SawmillCompat implements ICompat {

	// the upgrade item is registered when this class is loaded, which only happens when the Sawmill mod is present
	public static final DeferredHolder<Item, SawmillUpgradeItem> SAWMILL_UPGRADE = ModItems.ITEMS.registerItem("sawmill/sawmill_upgrade",
			properties -> new SawmillUpgradeItem(Config.SERVER.maxUpgradesPerStorage, properties));

	@Override
	public void init() {
		UpgradeContainerType<SawmillUpgradeItem.Wrapper, SawmillUpgradeContainer> containerType = new UpgradeContainerType<>(SawmillUpgradeContainer::new);
		UpgradeContainerRegistry.register(SAWMILL_UPGRADE.getId(), containerType);
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
			SawmillCompatClient.registerUpgradeTab(containerType);
		}
	}

	@Override
	public void setup() {
		// noop
	}
}
