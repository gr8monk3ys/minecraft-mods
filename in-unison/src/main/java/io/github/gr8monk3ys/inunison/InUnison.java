package io.github.gr8monk3ys.inunison;

import io.github.gr8monk3ys.inunison.swarm.Bushes;
import io.github.gr8monk3ys.inunison.swarm.Glows;
import io.github.gr8monk3ys.inunison.swarm.Swarm;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Firefly bushes that learn to flash together. */
public class InUnison implements ModInitializer {
	public static final String MOD_ID = "inunison";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		InUnisonRules.init();
		Glows.init();
		Bushes.init();
		Swarm.init();
	}
}
