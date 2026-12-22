package com.aeldrin.amble.mixin;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Powder snow decides who can stand on it in this static check
// (leather boots, some mobs). Amble III players are added to that list.
@Mixin(PowderSnowBlock.class)
public class AmbleSnowMixin {

	@Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
	private static void amble$walkOnPowderSnow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (!(entity instanceof Player player)) return;
		if (!AmbleConfig.get(AmbleConfig.L3_POWDER_SNOW)) return;
		if (AmbleEnchantment.getAmbleLevel(player) < 3) return;

		cir.setReturnValue(true);
	}
}
