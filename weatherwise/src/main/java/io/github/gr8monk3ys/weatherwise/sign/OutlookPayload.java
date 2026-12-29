package io.github.gr8monk3ys.weatherwise.sign;

import io.github.gr8monk3ys.weatherwise.Weatherwise;
import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Tells a client which sign to draw. It carries the sign and not the countdown, so a client can't read the minutes. */
public record OutlookPayload(Outlook outlook) implements CustomPacketPayload {
	public static final Type<OutlookPayload> TYPE = new Type<>(Weatherwise.id("outlook"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OutlookPayload> CODEC = ByteBufCodecs.VAR_INT
		.map(i -> new OutlookPayload(Outlook.values()[Math.floorMod(i, Outlook.values().length)]), p -> p.outlook().ordinal()).cast();

	@Override
	public Type<OutlookPayload> type() {
		return TYPE;
	}
}
