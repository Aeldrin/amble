package com.aeldrin.amble.compat.jei;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.compat.AmbleBookInfo;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class AmbleJeiPlugin implements IModPlugin {

	@Override
	public ResourceLocation getPluginUid() {
		return ResourceLocation.fromNamespaceAndPath(Amble.MODID, "jei_plugin");
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		for (AmbleBookInfo info : AmbleBookInfo.all()) {
			registration.addIngredientInfo(info.book(), VanillaTypes.ITEM_STACK,
				info.lines().toArray(Component[]::new));
		}
	}
}
