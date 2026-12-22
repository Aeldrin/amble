package com.aeldrin.amble;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Client-only entry point: adds the Config button in the Mods list.
// Server config is editable there while a singleplayer world is open;
// on a dedicated server it is edited in serverconfig/amble-server.toml.
@Mod(value = Amble.MODID, dist = Dist.CLIENT)
public class AmbleClient {

	public AmbleClient(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
}
