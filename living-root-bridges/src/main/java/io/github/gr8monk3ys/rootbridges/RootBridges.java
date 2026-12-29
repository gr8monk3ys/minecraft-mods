package io.github.gr8monk3ys.rootbridges;

import io.github.gr8monk3ys.rootbridges.bridge.Bridges;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Mangrove roots creep along bamboo laid across a gap and knit into a bridge that mends itself. */
public class RootBridges implements ModInitializer {
	public static final String MOD_ID = "rootbridges";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		RootBridgesRules.init();
		Bridges.init();
	}
}
