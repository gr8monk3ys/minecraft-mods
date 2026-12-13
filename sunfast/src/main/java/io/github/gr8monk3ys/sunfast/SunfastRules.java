package io.github.gr8monk3ys.sunfast;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rules of design spec rules 8 and 10. */
public final class SunfastRules {
	/** Whether dyed wool and carpet fade in the sun. */
	public static final GameRule<Boolean> FADING = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Sunfast.id("fading"));
	/** How fast fading goes, in percent of the default (about 2.5 days of sunlight per stage). */
	public static final GameRule<Integer> FADE_SPEED = GameRuleBuilder.forInteger(100).range(0, 10_000).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Sunfast.id("fade_speed"));
	/** Whether moss, lichen, vines and snow favour north faces. */
	public static final GameRule<Boolean> NORTH_MOSS = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.UPDATES)
		.buildAndRegister(Sunfast.id("north_moss"));

	private SunfastRules() {
	}

	public static void init() {
	}
}
