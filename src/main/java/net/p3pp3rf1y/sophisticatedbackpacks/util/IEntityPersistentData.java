package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.nbt.CompoundTag;

/** Implemented by every entity through MixinEntity: the equivalent of NeoForge's per entity persistent data (saved with the entity). */
public interface IEntityPersistentData {
	CompoundTag sophisticatedbackpacks$getPersistentData();
}
