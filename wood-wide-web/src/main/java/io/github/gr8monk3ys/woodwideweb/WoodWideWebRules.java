package io.github.gr8monk3ys.woodwideweb;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rules of design spec rules 3, 5 and 8. */
public final class WoodWideWebRules {
	public static final GameRule<Boolean> NETWORK = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(WoodWideWeb.id("network"));
	public static final GameRule<Integer> LINK_RADIUS = GameRuleBuilder.forInteger(12).range(1, 32).category(GameRuleCategory.UPDATES)
		.buildAndRegister(WoodWideWeb.id("link_radius"));
	public static final GameRule<Integer> MOTHER_TREE_BONUS = GameRuleBuilder.forInteger(100).range(0, 1000).category(GameRuleCategory.UPDATES)
		.buildAndRegister(WoodWideWeb.id("mother_tree_bonus"));

	private WoodWideWebRules() {
	}

	public static void init() {
	}
}
