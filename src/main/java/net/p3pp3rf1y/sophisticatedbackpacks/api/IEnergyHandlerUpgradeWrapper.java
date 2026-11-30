package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

public interface IEnergyHandlerUpgradeWrapper {
	@Nullable
	EnergyHandler wrapStorage(@Nullable EnergyHandler energyStorage);
}
