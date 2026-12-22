package com.aeldrin.amble;

import com.aeldrin.amble.client.AirJumpIndicator;
import com.aeldrin.amble.config.AmbleClientConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// Client-only entry point: adds the Config button in the Mods list.
// Server config is editable there while a singleplayer world is open;
// on a dedicated server it is edited in serverconfig/amble-server.toml.
@Mod(value = Amble.MODID, dist = Dist.CLIENT)
public class AmbleClient {

	public AmbleClient(IEventBus modEventBus, ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, AmbleClientConfig.SPEC);
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
		modEventBus.addListener(AmbleClient::registerGuiLayers);
	}

	private static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.CROSSHAIR,
			ResourceLocation.fromNamespaceAndPath(Amble.MODID, "air_jumps"),
			AirJumpIndicator::render);
	}
}
