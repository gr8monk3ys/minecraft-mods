package io.github.gr8monk3ys.hitchhikers;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rules of design spec rules 5 and 7. */
public final class HitchhikersRules {
	/** Whether animals pick up and drop seeds at all. */
	public static final GameRule<Boolean> SEEDS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Hitchhikers.id("seeds"));
	/** How many plants an area may hold before nothing more is sown there. */
	public static final GameRule<Integer> PLANTS_PER_AREA = GameRuleBuilder.forInteger(12).range(0, 289).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Hitchhikers.id("plants_per_area"));

	private HitchhikersRules() {
	}

	public static void init() {
	}
}
