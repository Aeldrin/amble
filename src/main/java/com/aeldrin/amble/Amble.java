package com.aeldrin.amble;

import com.aeldrin.amble.advancement.ModTriggers;
import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.ModEnchantments;
import com.aeldrin.amble.loot.ModLootModifiers;
import com.aeldrin.amble.network.DoubleJumpPacket;
import com.aeldrin.amble.network.RestoreAirJumpsPacket;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(Amble.MODID)
public class Amble {

	public static final String MODID = "amble";
	public static final Logger LOGGER = LogUtils.getLogger();

	public Amble(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.SERVER, AmbleConfig.SPEC);
		ModLootModifiers.LOOT_MODIFIERS.register(modEventBus);
		ModTriggers.TRIGGERS.register(modEventBus);
		modEventBus.addListener(this::registerPayloads);
		modEventBus.addListener(this::sendModMessages);
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1.1");
		registrar.playToServer(
			DoubleJumpPacket.TYPE,
			DoubleJumpPacket.CODEC,
			DoubleJumpPacket::handle
		);
		registrar.playToClient(
			RestoreAirJumpsPacket.TYPE,
			RestoreAirJumpsPacket.CODEC,
			RestoreAirJumpsPacket::handle
		);
	}

	// Apothic Enchanting raises max levels of all enchantments; Amble ends at III.
	// Does nothing when that mod is not installed.
	private void sendModMessages(InterModEnqueueEvent event) {
		InterModComms.sendTo("apothic_enchanting", "set_ench_hard_cap",
			() -> Pair.of(ModEnchantments.AMBLE, 3));
	}
}
