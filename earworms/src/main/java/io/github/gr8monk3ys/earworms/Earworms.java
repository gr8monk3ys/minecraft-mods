package io.github.gr8monk3ys.earworms;

import io.github.gr8monk3ys.earworms.song.Ears;
import io.github.gr8monk3ys.earworms.song.Humming;
import io.github.gr8monk3ys.earworms.song.Listening;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

/** Villagers learn tunes played near them, hum them, and pass them on. */
public class Earworms implements ModInitializer {
	public static final String MOD_ID = "earworms";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		EarwormsRules.init();
		Ears.init();
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			Listening.tick(level);
			Humming.tick(level);
		});
	}
}
