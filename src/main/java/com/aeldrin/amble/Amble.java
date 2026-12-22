package com.aeldrin.amble;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.ModEnchantments;
import com.aeldrin.amble.loot.ModLootModifiers;
import com.aeldrin.amble.network.DoubleJumpPacket;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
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
		modEventBus.addListener(this::registerPayloads);
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1.0");
		registrar.playToServer(
			DoubleJumpPacket.TYPE,
			DoubleJumpPacket.CODEC,
			DoubleJumpPacket::handle
		);
	}
}
