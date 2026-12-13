package io.github.gr8monk3ys.sunfast;

import io.github.gr8monk3ys.sunfast.fade.FadeBlocks;
import io.github.gr8monk3ys.sunfast.fade.Fading;
import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Sunfast implements ModInitializer {
	public static final String MOD_ID = "sunfast";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		SunfastRules.init();
		FadeBlocks.init();
		Fading.init();
		NorthMoss.init();
	}
}
