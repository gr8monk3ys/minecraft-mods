package io.github.gr8monk3ys.woodwideweb.test;

import io.github.gr8monk3ys.woodwideweb.logic.Growth;
import io.github.gr8monk3ys.woodwideweb.web.Network;
import io.github.gr8monk3ys.woodwideweb.web.WebGrowth;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 8. */
public class NetworkGameTests {
	private static final BlockPos A = new BlockPos(2, 1, 4);

	private static BlockPos abs(GameTestHelper helper, BlockPos relative) {
		return helper.absolutePos(relative);
	}

	private static List<Network.Tree> near(GameTestHelper helper, BlockPos relative) {
		ServerLevel level = helper.getLevel();
		return Network.treesNear(level, abs(helper, relative), Network.radius(level));
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void treesTwelveApartLink(GameTestHelper helper) {
		Grove.networkedTree(helper, A);
		Grove.networkedTree(helper, A.east(12));
		helper.assertValueEqual(near(helper, A).size(), 2, "networked trees within 12 of the first");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void treesThirteenApartDoNotLink(GameTestHelper helper) {
		Grove.networkedTree(helper, A);
		Grove.networkedTree(helper, A.east(13));
		helper.assertValueEqual(near(helper, A).size(), 1, "networked trees within 12 of the first");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void aPillarWithoutLeavesOrATreeWithoutAMushroomIsNotNetworked(GameTestHelper helper) {
		Grove.tree(helper, A, 5, false);
		Grove.mushroom(helper, A);
		Grove.tree(helper, A.east(6), 4, true);
		helper.assertTrue(Network.treeAt(helper.getLevel(), abs(helper, A)) == null, "a log pillar with a mushroom is a networked tree");
		helper.assertTrue(Network.treeAt(helper.getLevel(), abs(helper, A.east(6))) == null, "a tree without a mushroom is networked");
		helper.assertValueEqual(near(helper, A).size(), 0, "networked trees");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void saplingsGetMoreFromAMotherTree(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Grove.networkedTree(helper, A);
		BlockPos linked = A.east(4);
		BlockPos far = A.east(20);
		Grove.sapling(helper, linked);
		Grove.sapling(helper, far);
		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, linked)), Growth.LINKED_EXTRA, "extra chance near an ordinary tree");
		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, far)), 0.0, "extra chance with no tree in reach");

		BlockPos mother = A.east(8);
		Grove.motherTree(helper, mother);
		Grove.mushroom(helper, mother);
		helper.assertTrue(Network.treeAt(level, abs(helper, mother)).mother(), "a 2x2 dark oak should be a mother tree");
		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, linked)), 2 * Growth.LINKED_EXTRA, "extra chance near a mother tree");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void breakingTheMushroomOrFellingTheMotherTakesItAway(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos mother = A;
		Grove.motherTree(helper, mother);
		BlockPos mushroom = Grove.mushroom(helper, mother);
		BlockPos sapling = A.east(6);
		Grove.sapling(helper, sapling);
		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, sapling)), 2 * Growth.LINKED_EXTRA, "extra chance near the mother");
		helper.destroyBlock(mushroom);
		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, sapling)), 0.0, "extra chance after the mushroom is gone");
		helper.setBlock(mushroom, Blocks.BROWN_MUSHROOM);
		// Fell it: everything above the bottom layer goes, so no leaves touch the logs.
		for (int y = 1; y <= 4; y++) {
			for (int dx = -1; dx <= 2; dx++) {
				for (int dz = -1; dz <= 2; dz++) {
					helper.setBlock(mother.offset(dx, y, dz), Blocks.AIR);
				}
			}
		}

		helper.assertValueEqual(WebGrowth.extraChance(level, abs(helper, sapling)), 0.0, "extra chance after felling the mother");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE, maxTicks = 400)
	public void linkedSaplingsGrowFasterOnRandomTicks(GameTestHelper helper) {
		Grove.motherTree(helper, A);
		Grove.mushroom(helper, A);
		BlockPos linked = A.east(5);
		BlockPos far = A.east(25);
		Grove.sapling(helper, linked);
		Grove.sapling(helper, far);
		int[] rounds = {0};
		int[] steps = {0, 0};
		// The grove's light settles on another thread, so the ticks are spread out and only count while both have enough.
		helper.onEachTick(() -> {
			if (helper.getTick() < 5 || rounds[0] == 20 || !brightEnough(helper, linked) || !brightEnough(helper, far)) {
				return;
			}

			steps[0] += countSteps(helper, linked, 35);
			steps[1] += countSteps(helper, far, 35);
			rounds[0]++;
		});
		helper.succeedWhen(() -> {
			helper.assertValueEqual(rounds[0], 20, "rounds of 35 random ticks in enough light");
			// Expected about 3 in 7 against 1 in 7 of 700 ticks: some 300 against 100.
			helper.assertTrue(steps[0] > 1.8 * steps[1] && steps[1] > 40, "growth steps near a mother tree " + steps[0] + ", alone " + steps[1]);
		});
	}

	private static boolean brightEnough(GameTestHelper helper, BlockPos sapling) {
		return helper.getLevel().getMaxLocalRawBrightness(abs(helper, sapling.above())) >= SaplingBlock.BRIGHTNESS_FOR_SAPLING_GROWTH;
	}

	private static int countSteps(GameTestHelper helper, BlockPos sapling, int ticks) {
		int steps = 0;
		for (int i = 0; i < ticks; i++) {
			helper.randomTick(sapling);
			if (helper.getBlockState(sapling).getValue(SaplingBlock.STAGE) != 0) {
				steps++;
				helper.setBlock(sapling, Blocks.OAK_SAPLING);
			}
		}

		return steps;
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void boneMealOnOneLinkedSaplingHelpsAnother(GameTestHelper helper) {
		Grove.networkedTree(helper, A);
		BlockPos first = A.east(3);
		BlockPos second = A.east(6);
		Grove.sapling(helper, first);
		Grove.sapling(helper, second);
		// A pane above the first sapling stops it growing into a tree, so every dose lands on the same sapling and
		// nothing it grows can change the grove halfway through.
		helper.setBlock(first.above(2), Blocks.GLASS);
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		BlockPos at = abs(helper, first);
		int doses = 0;
		while (doses < 200 && helper.getBlockState(second).is(Blocks.OAK_SAPLING) && helper.getBlockState(second).getValue(SaplingBlock.STAGE) == 0) {
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 64));
			player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
			doses++;
		}

		helper.assertFalse(helper.getBlockState(second).is(Blocks.OAK_SAPLING) && helper.getBlockState(second).getValue(SaplingBlock.STAGE) == 0,
			"the second sapling never grew from %d doses on the first (first is %s, link %s)".formatted(doses, helper.getBlockState(first),
				Network.linkFor(helper.getLevel(), at)));
		helper.succeed();
	}

	/** Design spec rule 6: one dose in four, not every dose. */
	@GameTest(structure = Grove.STRUCTURE)
	public void sharedBoneMealHelpsAboutOneTimeInFour(GameTestHelper helper) {
		Grove.networkedTree(helper, A);
		BlockPos second = A.east(6);
		int grew = 0;
		for (int i = 0; i < 400; i++) {
			helper.setBlock(second, Blocks.OAK_SAPLING);
			WebGrowth.onBoneMeal(helper.getLevel(), abs(helper, A.east(3)), helper.getLevel().getRandom());
			grew += helper.getBlockState(second).getValue(SaplingBlock.STAGE);
		}

		helper.assertTrue(grew > 60 && grew < 140, "of 400 doses, " + grew + " helped the other sapling, not about 100");
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void boneMealDoesNotReachAnUnlinkedSapling(GameTestHelper helper) {
		BlockPos first = A;
		BlockPos second = A.east(3);
		Grove.sapling(helper, first);
		Grove.sapling(helper, second);
		RandomSource random = RandomSource.create(1L);
		for (int i = 0; i < 40; i++) {
			WebGrowth.onBoneMeal(helper.getLevel(), abs(helper, first), random);
		}

		helper.assertBlockState(second, Blocks.OAK_SAPLING.defaultBlockState());
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE)
	public void brushingARootShowsItsThreadsAndChangesNothing(GameTestHelper helper) {
		Grove.networkedTree(helper, A);
		Grove.networkedTree(helper, A.east(10));
		Grove.sapling(helper, A.east(4));
		ServerLevel level = helper.getLevel();
		Network.Tree tree = Network.treeAt(level, abs(helper, A));
		helper.assertValueEqual(WebGrowth.showThreads(level, tree), 2, "threads from the first tree");
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
		BlockPos mushroom = abs(helper, A.north());
		InteractionResult result = player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(mushroom), Direction.UP, mushroom, false));
		helper.assertTrue(result.consumesAction(), "brushing the mushroom should be handled, got " + result);
		helper.assertBlockPresent(Blocks.BROWN_MUSHROOM, A.north());
		helper.assertBlockPresent(Blocks.OAK_LOG, A);
		helper.succeed();
	}

	@GameTest(structure = Grove.STRUCTURE, environment = "woodwideweb-test:network_off")
	public void theGameRuleTurnsItOff(GameTestHelper helper) {
		Grove.motherTree(helper, A);
		Grove.mushroom(helper, A);
		BlockPos first = A.east(4);
		BlockPos second = A.east(6);
		Grove.sapling(helper, first);
		Grove.sapling(helper, second);
		helper.assertValueEqual(WebGrowth.extraChance(helper.getLevel(), abs(helper, first)), 0.0, "extra chance with the rule off");
		RandomSource random = RandomSource.create(2L);
		for (int i = 0; i < 40; i++) {
			WebGrowth.onBoneMeal(helper.getLevel(), abs(helper, first), random);
		}

		helper.assertBlockState(second, Blocks.OAK_SAPLING.defaultBlockState());
		helper.succeed();
	}
}
