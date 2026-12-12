package io.github.gr8monk3ys.seasoned.client;

import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class SeasonedClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			SeasoningTier tier = SeasoningFeature.tierOf(stack);
			if (tier != SeasoningTier.NONE) {
				lines.add(Math.min(1, lines.size()), Component.translatable(tierKey(tier)).withStyle(ChatFormatting.GOLD));
			}
		});
	}

	public static String tierKey(SeasoningTier tier) {
		return "seasoned.tier." + tier.name().toLowerCase(java.util.Locale.ROOT);
	}
}
