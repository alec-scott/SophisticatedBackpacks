package net.p3pp3rf1y.sophisticatedbackpacks.common;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.Entity;

/** Events NeoForge has but Fabric API does not; fired from the mixins in the mixin package. */
public final class BackpackEvents {
	private BackpackEvents() {
	}

	@FunctionalInterface
	public interface EntityTick {
		void onTick(Entity entity);
	}

	/** NeoForge EntityTickEvent.Post: after Entity#tick of an entity that is ticked by its level (both sides). */
	public static final Event<EntityTick> ENTITY_TICK_POST = EventFactory.createArrayBacked(EntityTick.class, listeners -> entity -> {
		for (EntityTick listener : listeners) {
			listener.onTick(entity);
		}
	});
}
