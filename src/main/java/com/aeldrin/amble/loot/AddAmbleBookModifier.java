package com.aeldrin.amble.loot;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.ModEnchantments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

// Appends an enchanted book with Amble to generated loot.
// Target loot table is set via conditions in the JSON, the enchantment level
// via the "level" field. Chance comes from the server config: "ominous" picks
// between the normal and ominous vault chance.
public class AddAmbleBookModifier extends LootModifier {

	public static final MapCodec<AddAmbleBookModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
		codecStart(inst)
			.and(Codec.intRange(1, 255).fieldOf("level").forGetter((AddAmbleBookModifier m) -> m.level))
			.and(Codec.BOOL.optionalFieldOf("ominous", false).forGetter((AddAmbleBookModifier m) -> m.ominous))
			.apply(inst, AddAmbleBookModifier::new)
	);

	private final int level;
	private final boolean ominous;

	public AddAmbleBookModifier(LootItemCondition[] conditions, int level, boolean ominous) {
		super(conditions);
		this.level = level;
		this.ominous = ominous;
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
		double chance = ominous
			? AmbleConfig.get(AmbleConfig.OMINOUS_VAULT_CHANCE)
			: AmbleConfig.get(AmbleConfig.VAULT_CHANCE);
		if (context.getRandom().nextDouble() >= chance) {
			return generatedLoot;
		}

		Optional<Holder.Reference<Enchantment>> amble = context.getLevel().registryAccess()
			.registryOrThrow(Registries.ENCHANTMENT)
			.getHolder(ModEnchantments.AMBLE);

		// Enchantment can be missing if a datapack removed it
		if (amble.isEmpty()) {
			return generatedLoot;
		}

		int lvl = Math.min(level, amble.get().value().getMaxLevel());
		generatedLoot.add(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(amble.get(), lvl)));
		return generatedLoot;
	}

	@Override
	public MapCodec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}
}
