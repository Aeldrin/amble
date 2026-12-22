package com.aeldrin.amble.client;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import com.aeldrin.amble.network.DoubleJumpPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Amble.MODID, value = Dist.CLIENT)
public class ClientJumpHandler {

	private static boolean wasJumping = false;
	private static int airTicks = 0;
	private static int airJumpsUsed = 0;
	private static int ticksSinceAirJump = 0;
	private static final int JUMP_DELAY_TICKS = 6;

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		Player player = mc.player;
		if (player == null || mc.level == null) return;

		boolean onGround = player.onGround();
		boolean jumping = mc.options.keyJump.isDown();

		if (onGround) {
			airTicks = 0;
			airJumpsUsed = 0;
		} else {
			airTicks++;
		}
		ticksSinceAirJump++;

		// Same delay after leaving ground and between air jumps,
		// so a quick double tap does not burn two jumps at once
		if (jumping && !wasJumping && !onGround
				&& airTicks >= JUMP_DELAY_TICKS && ticksSinceAirJump >= JUMP_DELAY_TICKS) {
			int level = AmbleEnchantment.getAmbleLevel(player);
			if (airJumpsUsed < AmbleEnchantment.getMaxAirJumps(level)
					&& AmbleEnchantment.canAirJumpNow(player)) {
				// Move the player right away on the client (it owns its own movement),
				// the server only validates and applies costs, sound and particles
				player.setDeltaMovement(AmbleEnchantment.computeAirJumpMotion(player, level));
				if (AmbleEnchantment.resetsFall(level)) {
					player.resetFallDistance();
				}
				PacketDistributor.sendToServer(new DoubleJumpPacket());
				airJumpsUsed++;
				ticksSinceAirJump = 0;
			}
		}

		wasJumping = jumping;
	}
}
