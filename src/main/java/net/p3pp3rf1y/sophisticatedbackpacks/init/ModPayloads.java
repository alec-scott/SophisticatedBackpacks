package net.p3pp3rf1y.sophisticatedbackpacks.init;

import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.network.*;

public class ModPayloads {
	private ModPayloads() {
	}

	public static void registerPayloads() {
		PayloadRegistrar.playToServer(BackpackOpenPayload.TYPE, BackpackOpenPayload.STREAM_CODEC, BackpackOpenPayload::handlePayload);
		PayloadRegistrar.playToServer(UpgradeTogglePayload.TYPE, UpgradeTogglePayload.STREAM_CODEC, UpgradeTogglePayload::handlePayload);
		PayloadRegistrar.playToServer(RequestBackpackInventoryContentsPayload.TYPE, RequestBackpackInventoryContentsPayload.STREAM_CODEC,
				RequestBackpackInventoryContentsPayload::handlePayload);
		PayloadRegistrar.playToClient(BackpackContentsPayload.TYPE, BackpackContentsPayload.STREAM_CODEC, BackpackContentsPayload::handlePayload);
		PayloadRegistrar.playToClient(BackpackAdditionalContentsPayload.TYPE, BackpackAdditionalContentsPayload.STREAM_CODEC,
				BackpackAdditionalContentsPayload::handlePayload);
		PayloadRegistrar.playToClient(BackpackSettingsPayload.TYPE, BackpackSettingsPayload.STREAM_CODEC, BackpackSettingsPayload::handlePayload);
		PayloadRegistrar.playToServer(InventoryInteractionPayload.TYPE, InventoryInteractionPayload.STREAM_CODEC, InventoryInteractionPayload::handlePayload);
		PayloadRegistrar.playToServer(BlockToolSwapPayload.TYPE, BlockToolSwapPayload.STREAM_CODEC, BlockToolSwapPayload::handlePayload);
		PayloadRegistrar.playToServer(EntityToolSwapPayload.TYPE, EntityToolSwapPayload.STREAM_CODEC, EntityToolSwapPayload::handlePayload);
		PayloadRegistrar.playToServer(BackpackClosePayload.TYPE, BackpackClosePayload.STREAM_CODEC, BackpackClosePayload::handlePayload);
		PayloadRegistrar.playToClient(SyncClientInfoPayload.TYPE, SyncClientInfoPayload.STREAM_CODEC, SyncClientInfoPayload::handlePayload);
		PayloadRegistrar.playToServer(AnotherPlayerBackpackOpenPayload.TYPE, AnotherPlayerBackpackOpenPayload.STREAM_CODEC,
				AnotherPlayerBackpackOpenPayload::handlePayload);
		PayloadRegistrar.playToServer(BlockPickPayload.TYPE, BlockPickPayload.STREAM_CODEC, BlockPickPayload::handlePayload);
		PayloadRegistrar.playToServer(RequestPlayerSettingsPayload.TYPE, RequestPlayerSettingsPayload.STREAM_CODEC, RequestPlayerSettingsPayload::handlePayload);
		PayloadRegistrar.playToClient(MobCatcherCaptureEffectPayload.TYPE, MobCatcherCaptureEffectPayload.STREAM_CODEC, MobCatcherCaptureEffectPayload::handlePayload);
		PayloadRegistrar.playToServer(MobCatcherReleasePayload.TYPE, MobCatcherReleasePayload.STREAM_CODEC, MobCatcherReleasePayload::handlePayload);
	}
}
