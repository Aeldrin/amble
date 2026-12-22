package com.aeldrin.amble.compat.emi;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.compat.AmbleBookInfo;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

@EmiEntrypoint
public class AmbleEmiPlugin implements EmiPlugin {

	@Override
	public void register(EmiRegistry registry) {
		for (AmbleBookInfo info : AmbleBookInfo.all()) {
			// EMI marks ids of recipes that are not in a datapack with a leading slash
			registry.addRecipe(new EmiInfoRecipe(
				List.of(EmiStack.of(info.book())),
				info.lines(),
				ResourceLocation.fromNamespaceAndPath(Amble.MODID, "/info/book_" + info.level())
			));
		}
	}
}
