package io.github.gr8monk3ys.weatherwise.client;

import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import io.github.gr8monk3ys.weatherwise.sign.OutlookPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public class WeatherwiseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(OutlookPayload.TYPE, (payload, context) -> SkySigns.outlook(payload.outlook()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SkySigns.outlook(Outlook.UNSURE));
		LevelRenderEvents.COLLECT_SUBMITS.register(MoonRing::submit);
	}
}
