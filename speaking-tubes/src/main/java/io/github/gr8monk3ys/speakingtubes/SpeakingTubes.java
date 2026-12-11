package io.github.gr8monk3ys.speakingtubes;

import io.github.gr8monk3ys.speakingtubes.relay.RelayFeature;
import io.github.gr8monk3ys.speakingtubes.tube.TubeFeature;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class SpeakingTubes implements ModInitializer {
	public static final String MOD_ID = "speakingtubes";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		TubeFeature.init();
		RelayFeature.init();
	}
}
