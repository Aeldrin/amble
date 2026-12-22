package com.aeldrin.amble.config;

import net.neoforged.neoforge.common.ModConfigSpec;

// Client config (config/amble-client.toml): only what this player sees
public class AmbleClientConfig {

	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.BooleanValue SHOW_INDICATOR;

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();

		SHOW_INDICATOR = b
			.translation("amble.configuration.show_indicator")
			.comment("Show the remaining air jumps below the crosshair while in the air")
			.define("show_indicator", true);

		SPEC = b.build();
	}
}
