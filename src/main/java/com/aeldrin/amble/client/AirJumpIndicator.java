package com.aeldrin.amble.client;

import com.aeldrin.amble.config.AmbleClientConfig;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

// Small dots under the crosshair while in the air: bright = jump left, dim = used
public class AirJumpIndicator {

	private static final int DOT = 3;
	// Same as the dot: the row is then always an odd number of pixels wide, like
	// the crosshair (15), and both have exactly the same center
	private static final int GAP = 3;

	// Distance from the screen center down to the dots. The attack indicator under
	// the crosshair ends 16 pixels below the center, the dots go right under it.
	private static final int OFFSET_Y = 9;
	private static final int OFFSET_Y_BELOW_ATTACK = 18;

	private static final int LEFT_COLOR = 0xE6FFFFFF;
	private static final int USED_COLOR = 0x50FFFFFF;
	private static final int OUTLINE_COLOR = 0x60000000;

	public static void render(GuiGraphics graphics, DeltaTracker delta) {
		if (!AmbleClientConfig.SHOW_INDICATOR.get()) return;

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
		if (!ClientJumpHandler.isAirborne() || !AmbleEnchantment.canAirJumpNow(player)) return;

		int max = AmbleEnchantment.getMaxAirJumps(AmbleEnchantment.getAmbleLevel(player));
		if (max <= 0) return;

		int left = max - ClientJumpHandler.getAirJumpsUsed();
		int width = max * DOT + (max - 1) * GAP;
		int x = (graphics.guiWidth() - width) / 2;
		boolean attackBelow = mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR;
		int y = graphics.guiHeight() / 2 + (attackBelow ? OFFSET_Y_BELOW_ATTACK : OFFSET_Y);

		for (int i = 0; i < max; i++) {
			graphics.fill(x - 1, y - 1, x + DOT + 1, y + DOT + 1, OUTLINE_COLOR);
			graphics.fill(x, y, x + DOT, y + DOT, i < left ? LEFT_COLOR : USED_COLOR);
			x += DOT + GAP;
		}
	}
}
