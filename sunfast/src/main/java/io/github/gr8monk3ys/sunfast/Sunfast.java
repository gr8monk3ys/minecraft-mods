package io.github.gr8monk3ys.sunfast;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Sunfast implements ModInitializer {
	public static final String MOD_ID = "sunfast";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
	}
}
