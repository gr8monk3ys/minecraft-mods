package io.github.gr8monk3ys.runoff;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The off switches of design spec rule 6. Streaks already on a wall stay until they are cleaned. */
public final class RunoffRules {
	public static final GameRule<Boolean> COPPER_STREAKS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Runoff.id("copper_streaks"));
	public static final GameRule<Boolean> RUST_STREAKS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Runoff.id("rust_streaks"));

	private RunoffRules() {
	}

	public static void init() {
	}
}
