package io.github.gr8monk3ys.earworms;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Earworms implements ModInitializer {
	public static final String MOD_ID = "earworms";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
	}
}
