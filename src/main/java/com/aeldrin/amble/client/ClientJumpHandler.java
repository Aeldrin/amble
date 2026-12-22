package com.aeldrin.amble.client;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import com.aeldrin.amble.network.DoubleJumpPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Amble.MODID, value = Dist.CLIENT)
public class ClientJumpHandler {

	private static final int JUMP_DELAY_TICKS = 6;
	// In the air gravity only lowers vertical speed; a gain this big within
	// one tick means another mod has just made its own air jump
	private static final double OTHER_JUMP_GAIN = 0.2;

	private static boolean wasJumping = false;
	private static int airTicks = 0;
	private static int airJumpsUsed = 0;
	private static int ticksSinceAirJump = 0;
	private static double tickStartSpeedY = 0;

	@SubscribeEvent
	public static void onClientTickStart(ClientTickEvent.Pre event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			tickStartSpeedY = player.getDeltaMovement().y;
		}
	}

	// Lowest priority: other double jumps (Cloud in a Bottle from Artifacts)
	// go first, so one key press never spends two jumps
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.isPaused()) return;

		boolean jumping = player.input.jumping;

		if (AmbleEnchantment.restoresAirJumps(player)) {
			airTicks = 0;
			airJumpsUsed = 0;
		} else {
			airTicks++;
		}
		ticksSinceAirJump++;

		if (jumping && !wasJumping && isReady() && !otherModJumped(player)) {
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

	// Same delay after leaving ground and between air jumps,
	// so a quick double tap does not burn two jumps at once
	private static boolean isReady() {
		return airTicks >= JUMP_DELAY_TICKS && ticksSinceAirJump >= JUMP_DELAY_TICKS;
	}

	private static boolean otherModJumped(LocalPlayer player) {
		return player.getDeltaMovement().y - tickStartSpeedY > OTHER_JUMP_GAIN;
	}

	// A wind burst gave the jumps back, see AmbleEnchantment.onExplosionKnockback
	public static void restoreAirJumps() {
		airJumpsUsed = 0;
	}

	// --- For the indicator ---

	public static boolean isAirborne() {
		return airTicks >= JUMP_DELAY_TICKS;
	}

	public static int getAirJumpsUsed() {
		return airJumpsUsed;
	}
}
