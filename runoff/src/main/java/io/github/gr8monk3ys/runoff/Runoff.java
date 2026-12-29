package io.github.gr8monk3ys.runoff;

import io.github.gr8monk3ys.runoff.streak.Streaks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Rain carries green off old copper and orange off iron, and streaks the wall below. */
public class Runoff implements ModInitializer {
	public static final String MOD_ID = "runoff";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		RunoffRules.init();
		Streaks.init();
	}
}
