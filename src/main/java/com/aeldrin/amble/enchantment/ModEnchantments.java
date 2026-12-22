package com.aeldrin.amble.enchantment;

import com.aeldrin.amble.Amble;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class ModEnchantments {

	public static final ResourceKey<Enchantment> AMBLE = ResourceKey.create(
		Registries.ENCHANTMENT,
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "amble")
	);

	public static void bootstrap(BootstrapContext<Enchantment> context) {
		var items = context.lookup(Registries.ITEM);
		var enchantments = context.lookup(Registries.ENCHANTMENT);

		context.register(AMBLE, Enchantment.enchantment(
			Enchantment.definition(
				items.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
				items.getOrThrow(ItemTags.FOOT_ARMOR_ENCHANTABLE),
				3,  // weight (rarity)
				3,  // max level (III only via anvil: vault loot gives up to II)
				Enchantment.dynamicCost(10, 8),
				Enchantment.dynamicCost(25, 8),
				1,  // anvil cost
				EquipmentSlotGroup.FEET
			)
		)
			// Incompatible with Frost Walker; checked both ways by the anvil,
			// so vanilla Frost Walker does not need to list Amble
			.exclusiveWith(HolderSet.direct(enchantments.getOrThrow(Enchantments.FROST_WALKER)))
			.build(AMBLE.location()));
	}
}
