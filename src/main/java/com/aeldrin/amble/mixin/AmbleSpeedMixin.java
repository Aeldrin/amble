package com.aeldrin.amble.mixin;

import com.aeldrin.amble.config.AmbleConfig;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class AmbleSpeedMixin {

	@Inject(method = "getBlockSpeedFactor", at = @At("RETURN"), cancellable = true)
	private void amble$ignoreSlowBlocks(CallbackInfoReturnable<Float> cir) {
		if ((Object) this instanceof Player player) {
			if (cir.getReturnValue() < 1.0f
					&& AmbleConfig.get(AmbleConfig.NO_BLOCK_SLOWDOWN)
					&& AmbleEnchantment.getAmbleLevel(player) >= 2) {
				cir.setReturnValue(1.0f);
			}
		}
	}
}
