package io.github.gr8monk3ys.woodwideweb.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Builds trees, mushrooms and saplings in the grove test structure (32 x 10 x 9, dirt floor at y 0). */
final class Grove {
	static final String STRUCTURE = "woodwideweb-test:grove";

	private Grove() {
	}

	private static BlockState leaves() {
		return Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	}

	/** A small oak: a trunk of {@code height} logs from {@code root} (y 1), a leaf crown at the top. */
	static void tree(GameTestHelper helper, BlockPos root, int height, boolean leaves) {
		for (int y = 0; y < height; y++) {
			helper.setBlock(root.above(y), Blocks.OAK_LOG);
		}

		if (leaves) {
			BlockPos top = root.above(height - 1);
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx != 0 || dz != 0) {
						helper.setBlock(top.offset(dx, 0, dz), leaves());
					}
				}
			}

			helper.setBlock(top.above(), leaves());
		}
	}

	/** A mother tree: a 2x2 trunk from {@code root} toward +x and +z, with a crown. */
	static void motherTree(GameTestHelper helper, BlockPos root) {
		for (int y = 0; y < 4; y++) {
			for (int dx = 0; dx <= 1; dx++) {
				for (int dz = 0; dz <= 1; dz++) {
					helper.setBlock(root.offset(dx, y, dz), Blocks.DARK_OAK_LOG);
				}
			}
		}

		for (int dx = -1; dx <= 2; dx++) {
			for (int dz = -1; dz <= 2; dz++) {
				helper.setBlock(root.offset(dx, 4, dz), leaves());
			}
		}
	}

	/** A brown mushroom on podzol (where it survives in daylight) on the -z side of the root. */
	static BlockPos mushroom(GameTestHelper helper, BlockPos root) {
		BlockPos at = root.north();
		helper.setBlock(at.below(), Blocks.PODZOL);
		helper.setBlock(at, Blocks.BROWN_MUSHROOM);
		return at;
	}

	static void networkedTree(GameTestHelper helper, BlockPos root) {
		tree(helper, root, 4, true);
		mushroom(helper, root);
	}

	/** An oak sapling with glowstone beside it, so it has light whatever the time of day. */
	static void sapling(GameTestHelper helper, BlockPos at) {
		helper.setBlock(at, Blocks.OAK_SAPLING);
		helper.setBlock(at.south().above(), Blocks.GLOWSTONE);
	}
}
