package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Replacement for NeoForge's {@code Entity#getPersistentData}, which must not be injected into vanilla classes (other mods inject the same signature). */
public final class EntityPersistentData {
	private EntityPersistentData() {
	}

	public static CompoundTag get(Entity entity) {
		return ((IEntityPersistentData) entity).sophisticatedbackpacks$getPersistentData();
	}
}
