package net.p3pp3rf1y.sophisticatedbackpacks.init;

import net.p3pp3rf1y.sophisticatedbackpacks.compat.CompatModIds;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.sawmill.SawmillCompat;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.trashslot.TrashSlotCompat;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.trinkets.TrinketsCompat;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatInfo;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;

public class ModCompat {
	private ModCompat() {
	}

	public static void register() {
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.TRINKETS), () -> TrinketsCompat::new);
		CompatRegistry.registerCompat(new CompatInfo(net.p3pp3rf1y.sophisticatedcore.compat.CompatModIds.TRASH_SLOT), () -> TrashSlotCompat::new);
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.SAWMILL), () -> SawmillCompat::new);
		// Botania and Chipped (both commented out upstream) have no Fabric 26.1.2 build, see PORTING-26.1.md
	}
}
