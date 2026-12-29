package io.github.gr8monk3ys.rootbridges.test;

import io.github.gr8monk3ys.rootbridges.bridge.Bridges;
import io.github.gr8monk3ys.rootbridges.bridge.LivingRootBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 8, in a ravine 16 long, 12 high and 9 wide with a mud floor. */
public class BridgeGameTests {
	private static final String RAVINE = "rootbridges-test:ravine";
	/** A root of the mangrove on the west bank, four blocks above the floor. */
	private static final BlockPos ROOT = new BlockPos(1, 5, 4);
	/** Far more random ticks than any one step needs. */
	private static final int TICKS = 400;

	private static BlockState guide(Direction.Axis axis) {
		return Blocks.BAMBOO_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	private static BlockState root(int age, Direction.Axis axis) {
		return Bridges.LIVING_ROOT.defaultBlockState().setValue(LivingRootBlock.AGE, age).setValue(LivingRootBlock.AXIS, axis);
	}

	/** A small mangrove whose roots reach {@link #ROOT}: roots, three logs and a crown. */
	private static void mangrove(GameTestHelper helper) {
		helper.setBlock(ROOT, Blocks.MANGROVE_ROOTS);
		helper.setBlock(ROOT.west(), Blocks.MANGROVE_ROOTS);
		for (int y = 1; y <= 3; y++) {
			helper.setBlock(ROOT.west().above(y), Blocks.MANGROVE_LOG);
		}

		helper.setBlock(ROOT.west().above(4), Blocks.MANGROVE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
	}

	private static void tick(GameTestHelper helper, BlockPos pos, int times) {
		for (int i = 0; i < times; i++) {
			helper.randomTick(pos);
		}
	}

	private static boolean isRoot(GameTestHelper helper, BlockPos pos) {
		return helper.getBlockState(pos).is(Bridges.LIVING_ROOT);
	}

	private static void assertUntouched(GameTestHelper helper, BlockPos pos, Block block, String why) {
		tick(helper, pos, TICKS);
		helper.assertTrue(helper.getBlockState(pos).is(block), why + ": became " + helper.getBlockState(pos));
	}

	@GameTest
	public void bambooAndRootsTickByThemselves(GameTestHelper helper) {
		helper.assertTrue(guide(Direction.Axis.X).isRandomlyTicking(), "bamboo blocks should tick");
		helper.assertTrue(root(0, Direction.Axis.X).isRandomlyTicking(), "living roots should tick");
		helper.assertFalse(Blocks.STRIPPED_BAMBOO_BLOCK.defaultBlockState().isRandomlyTicking(), "stripped bamboo should not tick");
		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void rootsCreepAlongTheBambooOneBlockAtATime(GameTestHelper helper) {
		mangrove(helper);
		for (int x = 1; x <= 6; x++) {
			helper.setBlock(ROOT.east(x), guide(Direction.Axis.X));
		}

		assertUntouched(helper, ROOT.east(2), Blocks.BAMBOO_BLOCK, "bamboo the roots have not reached");
		for (int x = 1; x <= 6; x++) {
			BlockPos pos = ROOT.east(x);
			tick(helper, pos, TICKS);
			helper.assertTrue(isRoot(helper, pos), "roots never took bamboo " + x + " blocks out");
			helper.assertValueEqual(helper.getBlockState(pos).getValue(LivingRootBlock.AXIS), Direction.Axis.X, "axis");
			tick(helper, pos, TICKS);
			helper.assertValueEqual(helper.getBlockState(pos).getValue(LivingRootBlock.AGE), LivingRootBlock.THICK, "age after a long time");
		}

		helper.succeed();
	}

	/** Thin roots can't carry on to the next block until they have knitted. */
	@GameTest(structure = RAVINE)
	public void thinRootsDoNotReachFurther(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.THIN, Direction.Axis.X));
		helper.setBlock(ROOT.east(2), guide(Direction.Axis.X));
		assertUntouched(helper, ROOT.east(2), Blocks.BAMBOO_BLOCK, "bamboo past thin roots");
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.KNITTED, Direction.Axis.X));
		tick(helper, ROOT.east(2), TICKS);
		helper.assertTrue(isRoot(helper, ROOT.east(2)), "bamboo past knitted roots should be taken");
		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void aBambooFloorAWallAndStrippedBambooAreLeftAlone(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1).below(), Blocks.STONE);
		helper.setBlock(ROOT.east(1), guide(Direction.Axis.X));
		assertUntouched(helper, ROOT.east(1), Blocks.BAMBOO_BLOCK, "a bamboo floor on stone");
		helper.setBlock(ROOT.north(), guide(Direction.Axis.Y));
		assertUntouched(helper, ROOT.north(), Blocks.BAMBOO_BLOCK, "an upright post on wild roots");
		helper.setBlock(ROOT.south(), Blocks.STRIPPED_BAMBOO_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
		assertUntouched(helper, ROOT.south(), Blocks.STRIPPED_BAMBOO_BLOCK, "stripped bamboo");
		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void aPostOnTheBridgeBecomesARootPost(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.THICK, Direction.Axis.X));
		helper.setBlock(ROOT.east(1).above(), guide(Direction.Axis.Y));
		tick(helper, ROOT.east(1).above(), TICKS);
		helper.assertTrue(isRoot(helper, ROOT.east(1).above()), "the post was not taken");
		helper.assertValueEqual(helper.getBlockState(ROOT.east(1).above()).getValue(LivingRootBlock.AXIS), Direction.Axis.Y, "axis");
		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void aBreakMendsWhileTheTreeStands(GameTestHelper helper) {
		mangrove(helper);
		for (int x = 1; x <= 8; x++) {
			helper.setBlock(ROOT.east(x), root(LivingRootBlock.THICK, Direction.Axis.X));
		}

		for (int x = 3; x <= 6; x++) {
			helper.setBlock(ROOT.east(x), Blocks.AIR);
		}

		for (int x = 2; x <= 5; x++) {
			tick(helper, ROOT.east(x), TICKS);
			helper.assertTrue(isRoot(helper, ROOT.east(x + 1)), "the break was not mended " + (x + 1) + " blocks out");
		}

		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void aBreakTooLongAndTheOpenEndStayOpen(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.THICK, Direction.Axis.X));
		helper.setBlock(ROOT.east(7), root(LivingRootBlock.THICK, Direction.Axis.X));
		tick(helper, ROOT.east(1), TICKS);
		helper.assertBlockPresent(Blocks.AIR, ROOT.east(2));
		// Two bridges side by side, two apart, never grow together.
		helper.setBlock(ROOT.east(1).north(2), root(LivingRootBlock.THICK, Direction.Axis.X));
		tick(helper, ROOT.east(1), TICKS);
		helper.assertBlockPresent(Blocks.AIR, ROOT.east(1).north());
		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void cuttingTheTreeStopsGrowthAndMending(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.THICK, Direction.Axis.X));
		helper.setBlock(ROOT.east(3), root(LivingRootBlock.THIN, Direction.Axis.X));
		helper.setBlock(ROOT.south(), guide(Direction.Axis.Z));
		for (int y = 1; y <= 3; y++) {
			helper.setBlock(ROOT.west().above(y), Blocks.AIR);
		}

		tick(helper, ROOT.east(1), TICKS);
		helper.assertBlockPresent(Blocks.AIR, ROOT.east(2));
		tick(helper, ROOT.east(3), TICKS);
		helper.assertValueEqual(helper.getBlockState(ROOT.east(3)).getValue(LivingRootBlock.AGE), LivingRootBlock.THIN, "age with no tree");
		assertUntouched(helper, ROOT.south(), Blocks.BAMBOO_BLOCK, "bamboo at a felled tree's roots");
		helper.succeed();
	}

	@GameTest(structure = RAVINE, maxTicks = 100)
	public void thinRootsHoldAChickenAndNotAPig(GameTestHelper helper) {
		BlockPos thin = new BlockPos(4, 5, 4);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				helper.setBlock(thin.offset(dx, 0, dz), root(LivingRootBlock.THIN, Direction.Axis.X));
				helper.setBlock(thin.offset(dx + 5, 0, dz), root(LivingRootBlock.KNITTED, Direction.Axis.X));
			}
		}

		var chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, thin.above());
		var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, thin.above());
		var luckyPig = helper.spawnWithNoFreeWill(EntityTypes.PIG, thin.east(5).above());
		helper.runAfterDelay(60, () -> {
			double top = helper.absolutePos(thin.above()).getY();
			helper.assertTrue(Math.abs(chicken.getY() - top) < 0.01, "the chicken is at " + chicken.getY() + ", not " + top);
			helper.assertTrue(pig.getY() < top - 3, "the pig did not fall through thin roots");
			helper.assertTrue(Math.abs(luckyPig.getY() - top) < 0.01, "knitted roots did not hold a pig");
			helper.succeed();
		});
	}

	private static InteractionResult boneMeal(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		BlockPos at = helper.absolutePos(pos);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 64));
		return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
	}

	@GameTest(structure = RAVINE)
	public void boneMealWalksTheRootsAcross(GameTestHelper helper) {
		mangrove(helper);
		for (int x = 1; x <= 3; x++) {
			helper.setBlock(ROOT.east(x), guide(Direction.Axis.X));
		}

		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		helper.assertTrue(boneMeal(helper, player, ROOT.east(1)).consumesAction(), "bone meal on the first bamboo did nothing");
		helper.assertValueEqual(player.getMainHandItem().getCount(), 63, "bone meal left");
		helper.assertTrue(isRoot(helper, ROOT.east(1)), "the first bamboo was not taken");
		boneMeal(helper, player, ROOT.east(1));
		boneMeal(helper, player, ROOT.east(1));
		helper.assertValueEqual(helper.getBlockState(ROOT.east(1)).getValue(LivingRootBlock.AGE), LivingRootBlock.THICK, "age after two doses");
		boneMeal(helper, player, ROOT.east(1));
		helper.assertTrue(isRoot(helper, ROOT.east(2)), "a dose on a thick root should reach the next bamboo");
		// Bamboo with no roots beside it takes no bone meal.
		helper.setBlock(new BlockPos(12, 5, 4), guide(Direction.Axis.X));
		boneMeal(helper, player, new BlockPos(12, 5, 4));
		helper.assertValueEqual(player.getMainHandItem().getCount(), 64, "bone meal left after lone bamboo");
		helper.succeed();
	}

	private static int drops(GameTestHelper helper, BlockState state, ItemStack tool, Item wanted) {
		return Block.getDrops(state, helper.getLevel(), helper.absolutePos(ROOT), null, null, tool).stream()
			.filter(stack -> stack.is(wanted)).mapToInt(ItemStack::getCount).sum();
	}

	@GameTest
	public void onlyThickRootsDropAnything(GameTestHelper helper) {
		ItemStack axe = new ItemStack(Items.IRON_AXE);
		ItemStack silk = new ItemStack(Items.IRON_AXE);
		silk.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
		for (int age = LivingRootBlock.THIN; age <= LivingRootBlock.THICK; age++) {
			BlockState state = root(age, Direction.Axis.X);
			int thick = age == LivingRootBlock.THICK ? 1 : 0;
			helper.assertValueEqual(drops(helper, state, axe, Items.MANGROVE_ROOTS), thick, "mangrove roots at age " + age);
			helper.assertValueEqual(drops(helper, state, axe, Bridges.LIVING_ROOT_ITEM), 0, "living roots at age " + age);
			helper.assertValueEqual(drops(helper, state, silk, Bridges.LIVING_ROOT_ITEM), thick, "living roots with Silk Touch at age " + age);
		}

		helper.succeed();
	}

	@GameTest(structure = RAVINE)
	public void rootsGrownUnderWaterKeepTheWater(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), root(LivingRootBlock.THICK, Direction.Axis.X));
		helper.setBlock(ROOT.east(2), Blocks.WATER);
		helper.setBlock(ROOT.east(3), root(LivingRootBlock.THICK, Direction.Axis.X));
		tick(helper, ROOT.east(1), TICKS);
		helper.assertTrue(isRoot(helper, ROOT.east(2)), "a break full of water should mend");
		helper.assertTrue(helper.getBlockState(ROOT.east(2)).getValue(LivingRootBlock.WATERLOGGED), "the mended block should hold the water");
		helper.succeed();
	}

	@GameTest(structure = RAVINE, environment = "rootbridges-test:growth_off")
	public void theGameRuleStopsEverything(GameTestHelper helper) {
		mangrove(helper);
		helper.setBlock(ROOT.east(1), guide(Direction.Axis.X));
		assertUntouched(helper, ROOT.east(1), Blocks.BAMBOO_BLOCK, "bamboo with growth off");
		helper.setBlock(ROOT.south(), root(LivingRootBlock.THIN, Direction.Axis.Z));
		tick(helper, ROOT.south(), TICKS);
		helper.assertValueEqual(helper.getBlockState(ROOT.south()).getValue(LivingRootBlock.AGE), LivingRootBlock.THIN, "age with growth off");
		helper.succeed();
	}
}
