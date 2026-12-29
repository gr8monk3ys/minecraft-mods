package io.github.gr8monk3ys.inunison;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/** The game rule of design spec rule 6. */
public final class InUnisonRules {
	public static final GameRule<Boolean> FLASHING = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC)
		.buildAndRegister(InUnison.id("flashing"));

	private InUnisonRules() {
	}

	public static void init() {
	}
}
