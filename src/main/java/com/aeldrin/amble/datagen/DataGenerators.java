package com.aeldrin.amble.datagen;

import com.aeldrin.amble.Amble;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = Amble.MODID, bus = EventBusSubscriber.Bus.MOD)
public class DataGenerators {

	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		var generator = event.getGenerator();
		var output = generator.getPackOutput();
		var lookupProvider = event.getLookupProvider();

		generator.addProvider(event.includeServer(),
			new EnchantmentDataGen(output, lookupProvider));
	}
}
