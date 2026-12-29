package io.github.gr8monk3ys.inunison.swarm;

import net.minecraft.world.level.block.Blocks;

/** Vanilla's firefly bush, kept apart from {@link Bushes} so the redstone mixin loads nothing else of this mod's early. */
public final class FireflyBushes {
	private FireflyBushes() {
	}

	public static boolean is(Object block) {
		return Blocks.FIREFLY_BUSH != null && block == Blocks.FIREFLY_BUSH;
	}
}
