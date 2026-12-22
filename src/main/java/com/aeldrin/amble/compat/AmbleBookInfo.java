package com.aeldrin.amble.compat;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.ModEnchantments;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

// Text about the Amble books, shared by the JEI, EMI and REI plugins (client only)
public record AmbleBookInfo(int level, ItemStack book, List<Component> lines) {

	private static final int LEVELS = 3;

	public static List<AmbleBookInfo> all() {
		var level = Minecraft.getInstance().level;
		if (level == null) return List.of();

		// Enchantment can be missing if a datapack removed it
		var amble = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
			.getHolder(ModEnchantments.AMBLE).orElse(null);
		if (amble == null) return List.of();

		List<AmbleBookInfo> result = new ArrayList<>();
		for (int i = 1; i <= LEVELS; i++) {
			ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(amble, i));
			result.add(new AmbleBookInfo(i, book, List.of(
				source(i),
				Component.translatable("enchantment.amble.amble.desc." + i)
			)));
		}
		return result;
	}

	private static Component source(int level) {
		return switch (level) {
			case 1 -> Component.translatable("amble.info.source.1", percent(AmbleConfig.VAULT_CHANCE));
			case 2 -> Component.translatable("amble.info.source.2", percent(AmbleConfig.OMINOUS_VAULT_CHANCE));
			default -> Component.translatable("amble.info.source.3");
		};
	}

	private static String percent(ModConfigSpec.DoubleValue chance) {
		return Math.round(AmbleConfig.get(chance) * 100) + "%";
	}
}
