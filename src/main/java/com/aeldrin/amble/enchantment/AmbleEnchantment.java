package com.aeldrin.amble.enchantment;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.config.AmbleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Amble.MODID)
public class AmbleEnchantment {

	private static final String TAG_KEY = "amble_data";
	private static final String TAG_AIR_JUMPS = "air_jumps";

	// Air jump strength: vanilla ground jump is 0.42 vertical
	private static final double AIR_JUMP_POWER = 0.42;
	private static final double AIR_JUMP_SPEED_MULT = 2.1;
	private static final double L3_AIR_JUMP_SPEED_MULT = 2.4;

	public static int getAmbleLevel(Player player) {
		ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
		if (boots.isEmpty()) return 0;
		var registry = player.level().registryAccess()
			.registryOrThrow(Registries.ENCHANTMENT);
		var holder = registry.getHolder(ModEnchantments.AMBLE).orElse(null);
		if (holder == null) return 0;
		return EnchantmentHelper.getItemEnchantmentLevel(holder, boots);
	}

	// How many jumps the player can make in the air before touching ground
	public static int getMaxAirJumps(int level) {
		if (level <= 0) return 0;
		if (level >= 3) return AmbleConfig.get(AmbleConfig.L3_AIR_JUMPS);
		return 1;
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		if (player.level().isClientSide) return;

		int level = getAmbleLevel(player);

		// Runs before the level check so modifiers are removed when boots come off
		AmbleLevel3.updateAttributes(player, level);

		if (level <= 0) return;

		if (player.onGround()) {
			CompoundTag data = getOrCreateData(player);
			if (data.getInt(TAG_AIR_JUMPS) != 0) {
				data.putInt(TAG_AIR_JUMPS, 0);
			}
		}
	}

	// Magma block hurts with hot_floor damage, not fire,
	// so Amble II cancels that damage type directly
	@SubscribeEvent
	public static void onIncomingDamage(LivingIncomingDamageEvent event) {
		if (!(event.getEntity() instanceof Player player)) return;
		if (!event.getSource().is(DamageTypes.HOT_FLOOR)) return;
		if (!AmbleConfig.get(AmbleConfig.MAGMA_IMMUNITY)) return;
		if (getAmbleLevel(player) < 2) return;

		event.setCanceled(true);
	}

	// Checks shared by client prediction and server validation
	public static boolean canAirJumpNow(Player player) {
		if (player.onGround()) return false;
		if (player.isFallFlying()) return false;
		if (player.getAbilities().flying) return false;
		return player.getFoodData().getFoodLevel() >= 1;
	}

	// Air jump velocity, computed on the client from its real motion.
	// The server does not track player velocity reliably, so computing it
	// there made the jump lag a few ticks and snap to a stale direction.
	public static Vec3 computeAirJumpMotion(Player player, int level) {
		Vec3 motion = player.getDeltaMovement();
		double hSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
		boolean strong = level >= 3;
		double speedMult = strong ? L3_AIR_JUMP_SPEED_MULT : AIR_JUMP_SPEED_MULT;
		double jumpPower = strong
			? AIR_JUMP_POWER + AmbleConfig.get(AmbleConfig.L3_JUMP_BONUS)
			: AIR_JUMP_POWER;
		double targetSpeed = Math.max(hSpeed, player.getSpeed() * speedMult);

		float yaw = player.getYRot();
		double lookX = -Math.sin(Math.toRadians(yaw));
		double lookZ = Math.cos(Math.toRadians(yaw));

		double newX, newZ;
		if (hSpeed > 0.01) {
			newX = (lookX * 0.7 + (motion.x / hSpeed) * 0.3) * targetSpeed;
			newZ = (lookZ * 0.7 + (motion.z / hSpeed) * 0.3) * targetSpeed;
		} else {
			newX = lookX * targetSpeed;
			newZ = lookZ * targetSpeed;
		}

		return new Vec3(newX, jumpPower, newZ);
	}

	// Whether this air jump should also reset fall distance
	public static boolean resetsFall(int level) {
		int fallResetLevel = AmbleConfig.get(AmbleConfig.JUMP_FALL_RESET_LEVEL);
		return fallResetLevel > 0 && level >= fallResetLevel;
	}

	// Server side of an air jump: the client has already moved the player.
	// Here we validate the jump count and apply the costs and effects.
	public static boolean tryDoubleJump(ServerPlayer player) {
		int level = getAmbleLevel(player);
		if (level <= 0) return false;
		if (!canAirJumpNow(player)) return false;

		CompoundTag data = getOrCreateData(player);
		int airJumps = data.getInt(TAG_AIR_JUMPS);
		if (airJumps >= getMaxAirJumps(level)) return false;

		player.serverLevel().playSound(null,
			player.getX(), player.getY(), player.getZ(),
			SoundEvents.BREEZE_WIND_CHARGE_BURST,
			SoundSource.PLAYERS,
			0.1f, 1.0f);

		player.serverLevel().sendParticles(
			ParticleTypes.CLOUD,
			player.getX(), player.getY(), player.getZ(),
			6, 0.2, 0.1, 0.2, 0.02);

		player.causeFoodExhaustion((float) AmbleConfig.get(AmbleConfig.JUMP_EXHAUSTION));

		// Fall damage is counted from the highest point of the fall;
		// resetting it lets a well-timed double jump save the player
		if (resetsFall(level)) {
			player.resetFallDistance();
		}

		int durabilityCost = AmbleConfig.get(AmbleConfig.JUMP_DURABILITY_COST);
		ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
		if (!boots.isEmpty() && durabilityCost > 0) {
			boots.hurtAndBreak(durabilityCost, player, EquipmentSlot.FEET);
		}

		data.putInt(TAG_AIR_JUMPS, airJumps + 1);
		return true;
	}

	@SubscribeEvent
	public static void onFall(LivingFallEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		if (getAmbleLevel(player) < 2) return;
		if (!AmbleConfig.get(AmbleConfig.SAFE_LANDING)) return;

		BlockPos below = player.blockPosition().below();

		if (player.level().getBlockState(below).is(Blocks.HAY_BLOCK)) {
			event.setCanceled(true);
			return;
		}

		if (player.level().getBlockState(below).is(Blocks.SLIME_BLOCK)) {
			event.setCanceled(true);
		}
	}

	private static CompoundTag getOrCreateData(Player player) {
		CompoundTag persistent = player.getPersistentData();
		if (!persistent.contains(TAG_KEY)) {
			persistent.put(TAG_KEY, new CompoundTag());
		}
		return persistent.getCompound(TAG_KEY);
	}
}
