package net.p3pp3rf1y.sophisticatedbackpacks.mixin;

import net.minecraft.world.item.ItemDisplayContext;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/**
 * Adds the SOPHISTICATEDBACKPACKS_WORN constant (NeoForge enumextensions.json: id -1, name "sophisticatedbackpacks:worn", fallback FIXED). The constant
 * is added right after $VALUES was assigned, so CODEC and BY_ID (built from values() afterwards) include it. The id is the next free one because
 * BY_ID is a continuous id map.
 */
@Mixin(ItemDisplayContext.class)
public abstract class MixinItemDisplayContext {
	@Shadow
	@Final
	@Mutable
	private static ItemDisplayContext[] $VALUES;

	@Invoker("<init>")
	private static ItemDisplayContext sophisticatedbackpacks$newConstant(String enumName, int ordinal, int id, String name) {
		throw new AssertionError();
	}

	@Inject(method = "<clinit>", at = @At(value = "FIELD", opcode = Opcodes.PUTSTATIC,
			target = "Lnet/minecraft/world/item/ItemDisplayContext;$VALUES:[Lnet/minecraft/world/item/ItemDisplayContext;", shift = At.Shift.AFTER))
	private static void sophisticatedbackpacks$addWornConstant(CallbackInfo ci) {
		ItemDisplayContext[] values = $VALUES;
		ItemDisplayContext[] extended = Arrays.copyOf(values, values.length + 1);
		extended[values.length] = sophisticatedbackpacks$newConstant("SOPHISTICATEDBACKPACKS_WORN", values.length, values.length,
				"sophisticatedbackpacks:worn");
		$VALUES = extended;
	}
}
