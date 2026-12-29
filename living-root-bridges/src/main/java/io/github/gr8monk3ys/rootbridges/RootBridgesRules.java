package io.github.gr8monk3ys.rootbridges;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rule of design spec rule 8. */
public final class RootBridgesRules {
	/** How fast roots creep, thicken and mend, in percent of the default. 0 stops them. */
	public static final GameRule<Integer> GROWTH_SPEED = GameRuleBuilder.forInteger(100).range(0, 10_000).category(GameRuleCategory.UPDATES)
		.buildAndRegister(RootBridges.id("growth_speed"));

	private RootBridgesRules() {
	}

	public static void init() {
	}
}
