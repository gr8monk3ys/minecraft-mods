package io.github.gr8monk3ys.hitchhikers;

import io.github.gr8monk3ys.hitchhikers.seed.Coats;
import io.github.gr8monk3ys.hitchhikers.seed.Sowing;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;

/** Seeds ride in animals' coats and come up along the paths they walk. */
public class Hitchhikers implements ModInitializer {
	public static final String MOD_ID = "hitchhikers";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		HitchhikersRules.init();
		Coats.init();
		Sowing.init();
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % Coats.EVERY == 0) {
				Coats.tick(level);
				Sowing.tick(level);
			}
		});
	}
}
