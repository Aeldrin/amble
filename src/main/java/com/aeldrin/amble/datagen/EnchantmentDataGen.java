package com.aeldrin.amble.datagen;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.enchantment.ModEnchantments;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class EnchantmentDataGen extends DatapackBuiltinEntriesProvider {

	public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
		.add(Registries.ENCHANTMENT, ModEnchantments::bootstrap);

	public EnchantmentDataGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, BUILDER, Set.of(Amble.MODID));
	}

	@Override
	public String getName() {
		return "Amble Enchantments";
	}
}
