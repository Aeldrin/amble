package com.aeldrin.amble.loot;

import com.aeldrin.amble.Amble;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModLootModifiers {

	public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
		DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Amble.MODID);

	// Adds an enchanted Amble book to loot; used for trial chamber vaults
	public static final Supplier<MapCodec<AddAmbleBookModifier>> ADD_AMBLE_BOOK =
		LOOT_MODIFIERS.register("add_amble_book", () -> AddAmbleBookModifier.CODEC);
}
