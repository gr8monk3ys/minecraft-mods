package io.github.gr8monk3ys.stalacpipe;

import io.github.gr8monk3ys.stalacpipe.stone.Drips;
import io.github.gr8monk3ys.stalacpipe.stone.Striking;
import io.github.gr8monk3ys.stalacpipe.stone.Tunings;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** Hanging dripstone, tuned with a flint, that rings when struck and drips a tune onto the stalagmites below. */
public class Stalacpipe implements ModInitializer {
	public static final String MOD_ID = "stalacpipe";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		StalacpipeRules.init();
		Tunings.init();
		Striking.init();
		Drips.init();
	}
}
