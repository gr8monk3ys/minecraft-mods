package io.github.gr8monk3ys.freshpour;

import io.github.gr8monk3ys.freshpour.pour.Prints;
import io.github.gr8monk3ys.freshpour.pour.WetConcrete;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

/** New concrete stays wet for a minute, and whoever crosses it leaves prints that stay. */
public class FreshPour implements ModInitializer {
	public static final String MOD_ID = "freshpour";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		FreshPourRules.init();
		Prints.init();
		WetConcrete.init();
	}
}
