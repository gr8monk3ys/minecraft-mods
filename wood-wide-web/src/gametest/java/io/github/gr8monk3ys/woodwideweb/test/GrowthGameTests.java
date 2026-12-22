package io.github.gr8monk3ys.woodwideweb.test;

import io.github.gr8monk3ys.woodwideweb.web.Network;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Real trees grown from real saplings, as a tree farm grows them. */
public class GrowthGameTests {
	private static final BlockPos MOTHER = new BlockPos(2, 1, 4);
	private static final BlockPos SAPLING = new BlockPos(12, 1, 4);
	private static final int TREES = 80;
	private static final int LIGHT_TO_GROW = 9;

	private static void clear(GameTestHelper helper, BlockPos at) {
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				for (int dy = 0; dy <= 14; dy++) {
					BlockPos pos = at.offset(dx, dy, dz);
					if (!helper.getBlockState(pos).isAir()) {
						helper.getLevel().setBlock(helper.absolutePos(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
		}
	}

	/** How many levels of leaves stand around the trunk: a birch grows exactly 4. */
	private static int leafLevels(GameTestHelper helper, BlockPos at) {
		int levels = 0;
		for (int dy = 0; dy <= 14; dy++) {
			boolean leaves = false;
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					leaves |= helper.getBlockState(at.offset(dx, dy, dz)).is(BlockTags.LEAVES);
				}
			}

			levels += leaves ? 1 : 0;
		}

		return levels;
	}

	/** The extra chance and vanilla's own can both come up on one tick; the sapling must still make one tree. */
	@GameTest(structure = Grove.STRUCTURE, maxTicks = 1200)
	public void aLinkedSaplingGrowsIntoOneTree(GameTestHelper helper) {
		Grove.motherTree(helper, MOTHER);
		Grove.mushroom(helper, MOTHER);
		helper.setBlock(SAPLING.south().below(), Blocks.GLOWSTONE);
		helper.setBlock(SAPLING.north().below(), Blocks.GLOWSTONE);
		List<String> wrong = new ArrayList<>();
		int[] grown = {0};
		// One tree at a time: plant it, wait for the light the last tree took away, grow it, look at it, clear it.
		helper.onEachTick(() -> {
			if (grown[0] == TREES) {
				return;
			}

			if (!helper.getBlockState(SAPLING).is(Blocks.BIRCH_SAPLING)) {
				clear(helper, SAPLING);
				helper.setBlock(SAPLING.below(), Blocks.DIRT);
				helper.setBlock(SAPLING, Blocks.BIRCH_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 1));
				return;
			}

			if (helper.getLevel().getMaxLocalRawBrightness(helper.absolutePos(SAPLING.above())) < LIGHT_TO_GROW) {
				return;
			}

			for (int i = 0; i < 1000 && helper.getBlockState(SAPLING).is(Blocks.BIRCH_SAPLING); i++) {
				helper.randomTick(SAPLING);
			}

			BlockState root = helper.getBlockState(SAPLING);
			int levels = leafLevels(helper, SAPLING);
			if (!root.is(Blocks.BIRCH_LOG) || levels != 4) {
				wrong.add("tree " + grown[0] + ": " + root.getBlock() + " with " + levels + " levels of leaves");
			}

			grown[0]++;
			clear(helper, SAPLING);
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(grown[0] == TREES, "only " + grown[0] + " of " + TREES + " trees grew");
			helper.assertTrue(wrong.isEmpty(), wrong.size() + " of " + TREES + " trees grew wrong: " + wrong);
		});
	}

	/** The network speeds growth up, but a sapling in the dark still waits for light as vanilla's do. */
	@GameTest(structure = Grove.STRUCTURE, maxTicks = 300)
	public void aLinkedSaplingStillNeedsLight(GameTestHelper helper) {
		Grove.motherTree(helper, MOTHER);
		Grove.mushroom(helper, MOTHER);
		helper.setBlock(SAPLING, Blocks.BIRCH_SAPLING);
		// A stone box around it, two blocks of air inside.
		for (int dy = 0; dy <= 2; dy++) {
			for (Direction side : Direction.Plane.HORIZONTAL) {
				helper.setBlock(SAPLING.above(dy).relative(side), Blocks.STONE);
			}
		}

		helper.setBlock(SAPLING.above(2), Blocks.STONE);
		BlockPos above = helper.absolutePos(SAPLING.above());
		helper.succeedWhen(() -> {
			helper.assertTrue(helper.getLevel().getMaxLocalRawBrightness(above) == 0, "the box is still lit");
			for (int i = 0; i < 500; i++) {
				helper.randomTick(SAPLING);
			}

			helper.assertBlockState(SAPLING, Blocks.BIRCH_SAPLING.defaultBlockState());
		});
	}

	/** Every tree a player can grow should be able to join, whatever natural ground it was planted in. */
	@GameTest(structure = Grove.STRUCTURE)
	public void treesGrownFromSaplingsCanJoinTheNetwork(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<String> wrong = new ArrayList<>();
		List<Block> saplings = List.of(Blocks.OAK_SAPLING, Blocks.BIRCH_SAPLING, Blocks.SPRUCE_SAPLING, Blocks.JUNGLE_SAPLING, Blocks.ACACIA_SAPLING,
			Blocks.CHERRY_SAPLING, Blocks.DARK_OAK_SAPLING, Blocks.PALE_OAK_SAPLING);
		List<Block> grounds = List.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.MOSS_BLOCK, Blocks.MUD);
		for (Block sapling : saplings) {
			boolean big = sapling == Blocks.DARK_OAK_SAPLING || sapling == Blocks.PALE_OAK_SAPLING;
			for (Block ground : grounds) {
				clear(helper, SAPLING);
				BlockState ready = sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
				for (int dx = 0; dx <= (big ? 1 : 0); dx++) {
					for (int dz = 0; dz <= (big ? 1 : 0); dz++) {
						helper.setBlock(SAPLING.offset(dx, -1, dz), ground);
						helper.setBlock(SAPLING.offset(dx, 0, dz), ready);
					}
				}

				BlockPos at = helper.absolutePos(SAPLING);
				for (int i = 0; i < 40 && level.getBlockState(at).is(sapling); i++) {
					((SaplingBlock) sapling).advanceTree(level, at, ready, level.getRandom());
				}

				String what = sapling + " on " + ground;
				if (!level.getBlockState(at).is(BlockTags.LOGS)) {
					wrong.add(what + " did not grow");
					continue;
				}

				Grove.mushroom(helper, SAPLING);
				if (Network.treeAt(level, at) == null) {
					wrong.add(what + " (now on " + level.getBlockState(at.below()).getBlock() + ") can't be networked");
				}
			}
		}

		clear(helper, SAPLING);
		helper.assertTrue(wrong.isEmpty(), wrong.size() + " of " + saplings.size() * grounds.size() + ": " + wrong);
		helper.succeed();
	}
}
