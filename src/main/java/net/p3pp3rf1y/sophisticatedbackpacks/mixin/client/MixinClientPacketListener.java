package net.p3pp3rf1y.sophisticatedbackpacks.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge BlockEntity#onDataPacket: called after the vanilla handling of a block entity update packet (which loads the block entity from the tag). */
@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener {
	@Shadow
	private ClientLevel level;

	@Inject(method = "handleBlockEntityData", at = @At("TAIL"))
	private void sophisticatedbackpacks$onDataPacket(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
		if (level != null && packet.getType() == ModBlocks.BACKPACK_TILE_TYPE.get()
				&& level.getBlockEntity(packet.getPos()) instanceof BackpackBlockEntity backpackBlockEntity) {
			backpackBlockEntity.onDataPacket(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), packet.getTag()));
		}
	}
}
