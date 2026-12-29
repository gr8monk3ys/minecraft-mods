package io.github.gr8monk3ys.weatherwise;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rule of design spec rule 6. */
public final class WeatherwiseRules {
	public static final GameRule<Boolean> SIGNS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC)
		.buildAndRegister(Weatherwise.id("signs"));

	private WeatherwiseRules() {
	}

	public static void init() {
	}
}
