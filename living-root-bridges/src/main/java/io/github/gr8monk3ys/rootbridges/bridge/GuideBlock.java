package io.github.gr8monk3ys.rootbridges.bridge;

import net.minecraft.world.level.block.Blocks;

/**
 * Vanilla's block of bamboo. Kept apart from {@link Bridges} so the random-tick mixin, which runs while vanilla's blocks
 * are still being built, never loads this mod's own block.
 */
public final class GuideBlock {
	private GuideBlock() {
	}

	/** Vanilla asks every block whether it ticks once its block list is complete, so the field is set by then. */
	public static boolean is(Object block) {
		return Blocks.BAMBOO_BLOCK != null && block == Blocks.BAMBOO_BLOCK;
	}
}
