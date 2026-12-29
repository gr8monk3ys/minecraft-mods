package io.github.gr8monk3ys.weatherwise;

import io.github.gr8monk3ys.weatherwise.sign.Signs;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Weather signs in the sky and among the animals, worked out from the weather the world already has coming. */
public class Weatherwise implements ModInitializer {
	public static final String MOD_ID = "weatherwise";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		WeatherwiseRules.init();
		Signs.init();
	}
}
