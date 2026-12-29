package io.github.gr8monk3ys.freshpour;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rule of design spec rule 7. */
public final class FreshPourRules {
	/** How long concrete takes prints after it sets, in seconds. 0 turns the mod off; prints already made stay. */
	public static final GameRule<Integer> WET_SECONDS = GameRuleBuilder.forInteger(60).range(0, 3600).category(GameRuleCategory.UPDATES)
		.buildAndRegister(FreshPour.id("wet_seconds"));

	private FreshPourRules() {
	}

	public static void init() {
	}
}
