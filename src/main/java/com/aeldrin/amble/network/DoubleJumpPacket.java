package com.aeldrin.amble.network;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.enchantment.AmbleEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DoubleJumpPacket() implements CustomPacketPayload {

	public static final Type<DoubleJumpPacket> TYPE = new Type<>(
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "double_jump")
	);

	public static final StreamCodec<FriendlyByteBuf, DoubleJumpPacket> CODEC =
		StreamCodec.unit(new DoubleJumpPacket());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(DoubleJumpPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (context.player() instanceof ServerPlayer serverPlayer) {
				AmbleEnchantment.tryDoubleJump(serverPlayer);
			}
		});
	}
}
