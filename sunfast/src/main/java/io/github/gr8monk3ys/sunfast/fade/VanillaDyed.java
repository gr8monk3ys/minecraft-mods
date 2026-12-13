package io.github.gr8monk3ys.sunfast.fade;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.world.level.block.Blocks;

/**
 * Vanilla's 16 dyed wool and 16 carpet blocks. Kept apart from {@link FadeBlocks} so the random-tick mixin, which runs
 * while vanilla's blocks are still being built, never loads Sunfast's own blocks.
 */
public final class VanillaDyed {
	private static Set<Object> blocks;

	private VanillaDyed() {
	}

	public static boolean is(Object block) {
		if (blocks == null) {
			// Vanilla asks every block whether it ticks once its block list is complete, so WOOL and CARPET are set by then.
			if (Blocks.WOOL == null || Blocks.CARPET == null) {
				return false;
			}

			Set<Object> set = Collections.newSetFromMap(new IdentityHashMap<>());
			set.addAll(Blocks.WOOL.asList());
			set.addAll(Blocks.CARPET.asList());
			blocks = set;
		}

		return blocks.contains(block);
	}
}
