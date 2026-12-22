package com.aeldrin.amble.compat.rei;

import com.aeldrin.amble.compat.AmbleBookInfo;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.network.chat.Component;

// On NeoForge REI finds plugins only by this annotation
@REIPluginClient
public class AmbleReiPlugin implements REIClientPlugin {

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		for (AmbleBookInfo info : AmbleBookInfo.all()) {
			DefaultInformationDisplay display = DefaultInformationDisplay.createFromEntry(
				EntryStacks.of(info.book()), info.book().getHoverName());
			for (Component line : info.lines()) {
				display.line(line);
			}
			registry.add(display);
		}
	}
}
