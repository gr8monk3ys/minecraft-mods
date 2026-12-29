package io.github.gr8monk3ys.stalacpipe;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rules of design spec rule 7. */
public final class StalacpipeRules {
	/** Whether tuned dripstone with water above it plays the stalagmites under it. */
	public static final GameRule<Boolean> DRIPS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC)
		.buildAndRegister(Stalacpipe.id("drips"));
	/** One ringing drip of each tuned stone falls in every so many ticks. */
	public static final GameRule<Integer> DRIP_INTERVAL = GameRuleBuilder.forInteger(160).range(20, 72_000).category(GameRuleCategory.MISC)
		.buildAndRegister(Stalacpipe.id("drip_interval"));

	private StalacpipeRules() {
	}

	public static void init() {
	}
}
