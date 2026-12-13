package io.github.gr8monk3ys.earworms;

import io.github.gr8monk3ys.earworms.logic.Discount;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rules of design spec rule 8. */
public final class EarwormsRules {
	/** Whether villagers listen to note blocks and to each other's humming. Tunes they know already stay. */
	public static final GameRule<Boolean> LEARNING = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC)
		.buildAndRegister(Earworms.id("learning"));
	/** How much cheaper a villager's trades are for a player whose tune it knows, in percent. */
	public static final GameRule<Integer> DISCOUNT_PERCENT = GameRuleBuilder.forInteger(10).range(0, Discount.MAX_PERCENT)
		.category(GameRuleCategory.MISC).buildAndRegister(Earworms.id("discount_percent"));
	/** Shortest time between one villager's hums, in ticks (a random half of it again is added each time). */
	public static final GameRule<Integer> HUM_COOLDOWN = GameRuleBuilder.forInteger(1200).range(20, 72_000)
		.category(GameRuleCategory.MISC).buildAndRegister(Earworms.id("hum_cooldown"));

	private EarwormsRules() {
	}

	public static void init() {
	}
}
