package com.aeldrin.amble.mixin;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Slime block slows walking entities inside its own stepOn() instead of
// using the block speed factor, so AmbleSpeedMixin does not cover it.
// Skipping stepOn for Amble II players removes the slowdown; bounce and
// fall damage negation live in other methods and stay untouched.
@Mixin(SlimeBlock.class)
public class AmbleSlimeMixin {

	// Vertical speed below this is treated as walking, not landing.
	// Same threshold vanilla stepOn uses to decide when to apply slowdown.
	@Unique
	private static final double AMBLE$WALK_THRESHOLD = 0.1;

	@Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
	private void amble$noSlimeSlowdown(Level level, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
		if (!AmbleConfig.get(AmbleConfig.NO_SLIME_SLOWDOWN)) return;
		if (entity instanceof Player player && AmbleEnchantment.getAmbleLevel(player) >= 2) {
			ci.cancel();
		}
	}

	// Slime reverses downward velocity on every ground contact, including the
	// tiny gravity step while walking. Vanilla hides that micro-bounce with the
	// stepOn slowdown; without it the player jitters. For Amble II players,
	// walking contacts land like a normal block, real falls still bounce.
	@Inject(method = "updateEntityAfterFallOn", at = @At("HEAD"), cancellable = true)
	private void amble$noWalkBounce(BlockGetter level, Entity entity, CallbackInfo ci) {
		if (!(entity instanceof Player player)) return;
		if (!AmbleConfig.get(AmbleConfig.NO_SLIME_SLOWDOWN)) return;
		if (Math.abs(entity.getDeltaMovement().y) >= AMBLE$WALK_THRESHOLD) return;
		if (AmbleEnchantment.getAmbleLevel(player) < 2) return;

		entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
		ci.cancel();
	}
}
