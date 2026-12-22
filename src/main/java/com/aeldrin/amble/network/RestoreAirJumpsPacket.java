package com.aeldrin.amble.network;

import com.aeldrin.amble.Amble;
import com.aeldrin.amble.client.ClientJumpHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Server to client: a wind burst gave the air jumps back
public record RestoreAirJumpsPacket() implements CustomPacketPayload {

	public static final Type<RestoreAirJumpsPacket> TYPE = new Type<>(
		ResourceLocation.fromNamespaceAndPath(Amble.MODID, "restore_air_jumps")
	);

	public static final StreamCodec<FriendlyByteBuf, RestoreAirJumpsPacket> CODEC =
		StreamCodec.unit(new RestoreAirJumpsPacket());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	// Runs only on the client, so the client class is never loaded on a server
	public static void handle(RestoreAirJumpsPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> ClientJumpHandler.restoreAirJumps());
	}
}
