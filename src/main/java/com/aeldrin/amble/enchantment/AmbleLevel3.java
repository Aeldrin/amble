package com.aeldrin.amble.enchantment;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.config.AmbleConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

// Amble III extras: stronger ground jump, higher safe fall, step up,
// silent steps, no trampling.
// Powder snow walking lives in AmbleSnowMixin, air jumps in AmbleEnchantment.
@EventBusSubscriber(modid = Amble.MODID)
public class AmbleLevel3 {

	private static final ResourceLocation JUMP_ID =
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "l3_jump");
	private static final ResourceLocation STEP_ID =
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "l3_step");
	private static final ResourceLocation SAFE_FALL_ID =
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "l3_safe_fall");

	// Vanilla step height is 0.6; +0.5 lets the player walk up full blocks.
	// If another mod already raises it, only the missing part is added.
	private static final double STEP_BONUS = 0.5;
	private static final double STEP_TARGET = 1.1;

	// Called every server tick from AmbleEnchantment.onPlayerTick.
	// Transient modifiers are not saved, and attributes sync to the client,
	// so the client moves with the same jump and step values.
	public static void updateAttributes(Player player, int level) {
		boolean l3 = level >= 3;
		double jumpBonus = AmbleConfig.get(AmbleConfig.L3_JUMP_BONUS);

		setModifier(player, Attributes.JUMP_STRENGTH, JUMP_ID,
			l3 && jumpBonus > 0 ? jumpBonus : 0);
		setModifier(player, Attributes.STEP_HEIGHT, STEP_ID,
			l3 && AmbleConfig.get(AmbleConfig.L3_STEP_UP) ? missingStep(player) : 0);

		// Three stronger jumps chained reach about 5 blocks, above the
		// vanilla 3 block safe fall, so the bonus covers the player's own jumps
		setModifier(player, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_ID,
			l3 ? AmbleConfig.get(AmbleConfig.L3_SAFE_FALL_BONUS) : 0);
	}

	private static double missingStep(Player player) {
		AttributeInstance instance = player.getAttribute(Attributes.STEP_HEIGHT);
		if (instance == null) return 0;

		// Step height without our own modifier
		double base = instance.getBaseValue();
		double multipliedBase = 0;
		double multipliedTotal = 1;
		for (AttributeModifier modifier : instance.getModifiers()) {
			if (modifier.is(STEP_ID)) continue;
			switch (modifier.operation()) {
				case ADD_VALUE -> base += modifier.amount();
				case ADD_MULTIPLIED_BASE -> multipliedBase += modifier.amount();
				case ADD_MULTIPLIED_TOTAL -> multipliedTotal *= 1 + modifier.amount();
			}
		}
		double others = base * (1 + multipliedBase) * multipliedTotal;
		return Math.max(0, Math.min(STEP_BONUS, STEP_TARGET - others));
	}

	// Amount 0 means "no modifier"; a changed amount (config edit) is re-applied
	private static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount) {
		AttributeInstance instance = player.getAttribute(attribute);
		if (instance == null) return;

		AttributeModifier current = instance.getModifier(id);
		if (current != null && current.amount() == amount) return;

		if (current != null) {
			instance.removeModifier(id);
		}
		if (amount != 0) {
			instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
		}
	}

	// Server-side vibrations: steps and landings of an Amble III player
	// are cancelled before sculk sensors or the warden can hear them
	@SubscribeEvent
	public static void onGameEvent(VanillaGameEvent event) {
		if (!(event.getCause() instanceof Player player)) return;

		var gameEvent = event.getVanillaEvent();
		if (!gameEvent.is(GameEvent.STEP.key()) && !gameEvent.is(GameEvent.HIT_GROUND.key())) return;
		if (!AmbleConfig.get(AmbleConfig.L3_SILENT_STEPS)) return;
		if (AmbleEnchantment.getAmbleLevel(player) < 3) return;

		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		if (!AmbleConfig.get(AmbleConfig.L3_NO_TRAMPLE)) return;
		if (AmbleEnchantment.getAmbleLevel(player) < 3) return;

		event.setCanceled(true);
	}
}
