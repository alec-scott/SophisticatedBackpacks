package net.p3pp3rf1y.sophisticatedbackpacks;

import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.p3pp3rf1y.sophisticatedbackpacks.client.ClientEventHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItemsClient;

/** Client entrypoint (the client part of the NeoForge @Mod constructor and FMLClientSetupEvent). */
public class SophisticatedBackpacksClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (!FabricLoader.getInstance().isModLoaded("configured")) {
			ConfigScreenFactoryRegistry.INSTANCE.register(SophisticatedBackpacks.MOD_ID, ConfigurationScreen::new);
		}
		ClientEventHandler.registerHandlers();
		ModItemsClient.registerScreensAndTabs();
		KeybindHandler.register();
	}
}
