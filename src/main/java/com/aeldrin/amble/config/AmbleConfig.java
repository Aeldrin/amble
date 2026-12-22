package com.aeldrin.amble.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// Server config: stored per world in serverconfig/amble-server.toml
// and synced to clients on join, so client-side mixins see the same values.
public class AmbleConfig {

	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.DoubleValue VAULT_CHANCE;
	public static final ModConfigSpec.DoubleValue OMINOUS_VAULT_CHANCE;

	public static final ModConfigSpec.IntValue JUMP_DURABILITY_COST;
	public static final ModConfigSpec.DoubleValue JUMP_EXHAUSTION;
	public static final ModConfigSpec.IntValue JUMP_FALL_RESET_LEVEL;
	public static final ModConfigSpec.BooleanValue WIND_CHARGE_REFUND;

	public static final ModConfigSpec.BooleanValue NO_BLOCK_SLOWDOWN;
	public static final ModConfigSpec.BooleanValue NO_SLIME_SLOWDOWN;
	public static final ModConfigSpec.BooleanValue MAGMA_IMMUNITY;
	public static final ModConfigSpec.BooleanValue SAFE_LANDING;

	public static final ModConfigSpec.IntValue L3_AIR_JUMPS;
	public static final ModConfigSpec.DoubleValue L3_JUMP_BONUS;
	public static final ModConfigSpec.DoubleValue L3_SAFE_FALL_BONUS;
	public static final ModConfigSpec.BooleanValue L3_STEP_UP;
	public static final ModConfigSpec.BooleanValue L3_SILENT_STEPS;
	public static final ModConfigSpec.BooleanValue L3_POWDER_SNOW;
	public static final ModConfigSpec.BooleanValue L3_NO_TRAMPLE;

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();

		b.translation(k("loot")).comment("Where Amble books can be found").push("loot");
		VAULT_CHANCE = b
			.translation(k("vault_chance"))
			.comment("Chance to add an Amble I book to a normal trial vault reward")
			.defineInRange("vault_chance", 0.1, 0.0, 1.0);
		OMINOUS_VAULT_CHANCE = b
			.translation(k("ominous_vault_chance"))
			.comment("Chance to add an Amble II book to an ominous trial vault reward")
			.defineInRange("ominous_vault_chance", 0.15, 0.0, 1.0);
		b.pop();

		b.translation(k("double_jump")).comment("Double jump (Amble I and above)").push("double_jump");
		JUMP_DURABILITY_COST = b
			.translation(k("durability_cost"))
			.comment("Boot durability spent per double jump")
			.defineInRange("durability_cost", 1, 0, 64);
		JUMP_EXHAUSTION = b
			.translation(k("exhaustion"))
			.comment("Food exhaustion added per double jump (vanilla jump while sprinting is 0.2)")
			.defineInRange("exhaustion", 0.05, 0.0, 4.0);
		JUMP_FALL_RESET_LEVEL = b
			.translation(k("fall_reset_level"))
			.comment("Minimum Amble level at which a double jump resets fall distance, 0 disables")
			.defineInRange("fall_reset_level", 2, 0, 3);
		WIND_CHARGE_REFUND = b
			.translation(k("wind_charge_refund"))
			.comment("Being hit by a wind burst gives the air jumps back")
			.define("wind_charge_refund", true);
		b.pop();

		b.translation(k("passives")).comment("Amble II passives").push("passives");
		NO_BLOCK_SLOWDOWN = b
			.translation(k("no_block_slowdown"))
			.comment("Ignore slowdown from soul sand, honey and other blocks with speed factor below 1")
			.define("no_block_slowdown", true);
		NO_SLIME_SLOWDOWN = b
			.translation(k("no_slime_slowdown"))
			.comment("Walk on slime blocks at normal speed")
			.define("no_slime_slowdown", true);
		MAGMA_IMMUNITY = b
			.translation(k("magma_immunity"))
			.comment("No damage from standing on magma blocks")
			.define("magma_immunity", true);
		SAFE_LANDING = b
			.translation(k("safe_landing"))
			.comment("No fall damage when landing on hay or slime blocks")
			.define("safe_landing", true);
		b.pop();

		b.translation(k("level_3")).comment("Amble III (anvil only: two Amble II combined)").push("level_3");
		L3_AIR_JUMPS = b
			.translation(k("air_jumps"))
			.comment("Jumps in the air before touching ground (levels I-II always get 1)")
			.defineInRange("air_jumps", 2, 1, 5);
		L3_JUMP_BONUS = b
			.translation(k("jump_bonus"))
			.comment("Added to both ground jump strength and air jump power (Jump Boost I is 0.1)")
			.defineInRange("jump_bonus", 0.1, 0.0, 1.0);
		L3_SAFE_FALL_BONUS = b
			.translation(k("safe_fall_bonus"))
			.comment("Blocks added to safe fall distance (vanilla 3), so chained air jumps do not hurt")
			.defineInRange("safe_fall_bonus", 3.0, 0.0, 64.0);
		L3_STEP_UP = b
			.translation(k("step_up"))
			.comment("Walk up full blocks without jumping")
			.define("step_up", true);
		L3_SILENT_STEPS = b
			.translation(k("silent_steps"))
			.comment("Walking and landing do not trigger sculk sensors or the warden")
			.define("silent_steps", true);
		L3_POWDER_SNOW = b
			.translation(k("powder_snow_walk"))
			.comment("Walk on powder snow like with leather boots")
			.define("powder_snow_walk", true);
		L3_NO_TRAMPLE = b
			.translation(k("no_trample"))
			.comment("Landing on farmland does not trample it")
			.define("no_trample", true);
		b.pop();

		SPEC = b.build();
	}

	// Translation key for the in-game config screen (Mods -> Amble -> Config)
	private static String k(String name) {
		return "amble.configuration." + name;
	}

	// Server config is not loaded outside a world (main menu, early client ticks);
	// fall back to the default value instead of throwing
	public static boolean get(ModConfigSpec.BooleanValue value) {
		return SPEC.isLoaded() ? value.get() : value.getDefault();
	}

	public static int get(ModConfigSpec.IntValue value) {
		return SPEC.isLoaded() ? value.get() : value.getDefault();
	}

	public static double get(ModConfigSpec.DoubleValue value) {
		return SPEC.isLoaded() ? value.get() : value.getDefault();
	}
}
