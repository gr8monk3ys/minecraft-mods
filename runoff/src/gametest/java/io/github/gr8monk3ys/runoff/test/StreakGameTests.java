package io.github.gr8monk3ys.runoff.test;

import io.github.gr8monk3ys.runoff.logic.Reach;
import io.github.gr8monk3ys.runoff.streak.Flow;
import io.github.gr8monk3ys.runoff.streak.StreakBlock;
import io.github.gr8monk3ys.runoff.streak.Streaks.Kind;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 6, on a stone pillar 9 high in the middle of an open floor. */
public class StreakGameTests {
	private static final String FACADE = "runoff-test:facade";
	private static final BlockPos TOP = new BlockPos(4, 9, 4);
	/** Enough rain to finish every streak on a pillar many times over. */
	private static final int DOWNPOUR = 400;

	private static Block block(String name) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.parse(name));
	}

	private static void pillar(GameTestHelper helper, Block top) {
		for (int y = 1; y < TOP.getY(); y++) {
			helper.setBlock(TOP.atY(y), Blocks.STONE_BRICKS);
		}

		helper.setBlock(TOP, top);
	}

	/** Rain as vanilla delivers it: the top block of the column is told that it rained on it. */
	private static void pourOn(GameTestHelper helper, BlockPos top, int times, Biome.Precipitation what) {
		ServerLevel level = helper.getLevel();
		BlockPos at = helper.absolutePos(top);
		for (int i = 0; i < times; i++) {
			BlockState state = level.getBlockState(at);
			state.getBlock().handlePrecipitation(state, level, at, what);
		}
	}

	private static Flow flow(GameTestHelper helper, Kind kind, Direction out, int down) {
		BlockState state = helper.getBlockState(TOP.relative(out).below(down));
		return state.is(kind.block()) ? state.getValue(StreakBlock.SIDES.get(out.getOpposite())) : Flow.NONE;
	}

	/** How long the streak on one side is, checking that it is a run ending in a tip with nothing below it. */
	private static int length(GameTestHelper helper, Kind kind, Direction out) {
		int length = 0;
		while (flow(helper, kind, out, length + 1) != Flow.NONE) {
			length++;
		}

		for (int down = 1; down <= length; down++) {
			helper.assertValueEqual(flow(helper, kind, out, down), down == length ? Flow.TIP : Flow.RUN, "flow " + down + " blocks down");
		}

		return length;
	}

	private static int total(GameTestHelper helper, Kind kind) {
		return Direction.Plane.HORIZONTAL.stream().mapToInt(out -> length(helper, kind, out)).sum();
	}

	@GameTest(structure = FACADE)
	public void rainDrawsGreenDownFromOldCopperBlockByBlock(GameTestHelper helper) {
		pillar(helper, block("minecraft:oxidized_copper"));
		// Two falls always find room, since no streak is shorter than two blocks. A third could pick a side that is full.
		for (int i = 1; i <= Reach.SHORTEST; i++) {
			pourOn(helper, TOP, 1, Biome.Precipitation.RAIN);
			helper.assertValueEqual(total(helper, Kind.COPPER), i, "blocks of streak after " + i + " falls of rain");
		}

		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		BlockPos metal = helper.absolutePos(TOP);
		for (Direction out : Direction.Plane.HORIZONTAL) {
			int reach = Reach.at(metal.getX(), metal.getY(), metal.getZ(), out.get2DDataValue());
			helper.assertValueEqual(length(helper, Kind.COPPER, out), reach, "full length to the " + out);
		}

		helper.succeed();
	}

	@GameTest(structure = FACADE)
	public void ironBarsLowerInTheWallStreakOrange(GameTestHelper helper) {
		pillar(helper, Blocks.STONE_BRICKS);
		helper.setBlock(TOP.below(2), Blocks.IRON_BLOCK);
		helper.setBlock(TOP.below(3), Blocks.IRON_BLOCK);
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		helper.assertValueEqual(flow(helper, Kind.RUST, Direction.NORTH, 3), Flow.NONE, "iron streaks the wall under it, not itself");
		helper.assertTrue(flow(helper, Kind.RUST, Direction.NORTH, 4) != Flow.NONE, "no streak under the iron");
		helper.assertTrue(flow(helper, Kind.RUST, Direction.EAST, 5) != Flow.NONE, "the streak should be at least two long");
		helper.succeed();
	}

	@GameTest(structure = FACADE)
	public void waxedNewAndPlainBlocksAndSnowStreakNothing(GameTestHelper helper) {
		for (Block top : new Block[] {block("minecraft:waxed_oxidized_copper"), block("minecraft:copper_block"), Blocks.STONE}) {
			pillar(helper, top);
			pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
			helper.assertValueEqual(total(helper, Kind.COPPER), 0, "streaks under " + top);
		}

		pillar(helper, block("minecraft:weathered_copper"));
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.SNOW);
		helper.assertValueEqual(total(helper, Kind.COPPER), 0, "streaks from snow");
		helper.succeed();
	}

	/** Every id in the tags that the game knows is really there, so a renamed block can't drop out quietly. */
	@GameTest
	public void theMetalTagsAreFull(GameTestHelper helper) {
		for (String age : new String[] {"exposed", "weathered", "oxidized"}) {
			for (String shape : new String[] {"copper", "cut_copper", "cut_copper_stairs", "chiseled_copper", "copper_grate", "copper_bulb",
				"copper_bars", "copper_chain", "copper_lantern", "lightning_rod"}) {
				Block metal = block("minecraft:" + age + "_" + shape);
				helper.assertTrue(metal != Blocks.AIR && Kind.COPPER.bleeds(metal.defaultBlockState()), age + "_" + shape + " does not bleed");
				Block waxed = block("minecraft:waxed_" + age + "_" + shape);
				helper.assertFalse(Kind.COPPER.bleeds(waxed.defaultBlockState()), "waxed " + shape + " bleeds");
			}
		}

		for (Block metal : new Block[] {Blocks.IRON_BLOCK, Blocks.IRON_BARS, Blocks.IRON_TRAPDOOR, Blocks.HOPPER, Blocks.ANVIL}) {
			helper.assertTrue(Kind.RUST.bleeds(metal.defaultBlockState()), metal + " does not rust");
		}

		helper.succeed();
	}

	@GameTest(structure = FACADE)
	public void aStreakStopsAtAnythingInItsWay(GameTestHelper helper) {
		pillar(helper, block("minecraft:oxidized_copper"));
		helper.setBlock(TOP.north().below(2), Blocks.TORCH);
		helper.setBlock(TOP.south(), Blocks.STONE);
		helper.setBlock(TOP.below(2), Blocks.OAK_FENCE);
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		helper.assertValueEqual(length(helper, Kind.COPPER, Direction.NORTH), 1, "stopped by a torch");
		helper.assertValueEqual(length(helper, Kind.COPPER, Direction.SOUTH), 0, "the face beside the metal is covered");
		helper.assertValueEqual(length(helper, Kind.COPPER, Direction.EAST), 1, "stopped where the wall is a fence");
		helper.succeed();
	}

	@GameTest(structure = FACADE)
	public void breakingTheWallTakesItsStreakAndPlacingCoversIt(GameTestHelper helper) {
		pillar(helper, block("minecraft:oxidized_copper"));
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		helper.assertTrue(helper.getBlockState(TOP.north().below()).canBeReplaced(), "a streak should make way for a block");
		helper.setBlock(TOP.below(), Blocks.AIR);
		for (Direction out : Direction.Plane.HORIZONTAL) {
			helper.assertBlockPresent(Blocks.AIR, TOP.relative(out).below());
		}

		helper.succeed();
	}

	@GameTest(structure = FACADE)
	public void aBrushTakesOneStreakOffACorner(GameTestHelper helper) {
		// A space in an inside corner, with a wall to its north and one to its east.
		BlockPos corner = new BlockPos(4, 3, 4);
		helper.setBlock(corner.north(), Blocks.STONE);
		helper.setBlock(corner.east(), Blocks.STONE);
		BlockState both = Kind.RUST.block().defaultBlockState()
			.setValue(StreakBlock.SIDES.get(Direction.NORTH), Flow.TIP).setValue(StreakBlock.SIDES.get(Direction.EAST), Flow.RUN);
		helper.setBlock(corner, both);
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		ItemStack brush = new ItemStack(Items.BRUSH);
		player.setItemInHand(InteractionHand.MAIN_HAND, brush);
		BlockPos at = helper.absolutePos(corner);
		InteractionResult result = player.gameMode.useItemOn(player, helper.getLevel(), brush, InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(at), Direction.WEST, at, false));
		helper.assertTrue(result.consumesAction(), "the brush did nothing");
		helper.assertTrue(helper.getBlockState(corner) == both.setValue(StreakBlock.SIDES.get(Direction.EAST), Flow.NONE),
			"the wrong streak went: " + helper.getBlockState(corner));
		player.gameMode.useItemOn(player, helper.getLevel(), brush, InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(at), Direction.WEST, at, false));
		helper.assertBlockPresent(Blocks.AIR, corner);
		helper.assertValueEqual(brush.getDamageValue(), 2, "wear on the brush");
		helper.succeed();
	}

	@GameTest(structure = FACADE, environment = "runoff-test:off")
	public void theGameRulesTurnItOff(GameTestHelper helper) {
		pillar(helper, block("minecraft:oxidized_copper"));
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		helper.setBlock(TOP, Blocks.IRON_BLOCK);
		pourOn(helper, TOP, DOWNPOUR, Biome.Precipitation.RAIN);
		helper.assertValueEqual(total(helper, Kind.COPPER) + total(helper, Kind.RUST), 0, "streaks with both rules off");
		helper.succeed();
	}

	/** The real thing: rain switched on over sixteen pillars and nothing else touched. */
	@GameTest(structure = FACADE, environment = "runoff-test:rain", skyAccess = true, maxTicks = 8000)
	public void realRainDoesItByItself(GameTestHelper helper) {
		for (int x = 1; x <= 7; x += 2) {
			for (int z = 1; z <= 7; z += 2) {
				for (int y = 1; y <= 4; y++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
				}

				helper.setBlock(new BlockPos(x, 5, z), block("minecraft:oxidized_copper"));
			}
		}

		var server = helper.getLevel().getServer();
		// The test world is a desert, where it never rains.
		BlockPos from = helper.absolutePos(BlockPos.ZERO);
		BlockPos to = helper.absolutePos(new BlockPos(8, 6, 8));
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "fillbiome %d %d %d %d %d %d minecraft:plains"
			.formatted(from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ()));
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "weather rain 1000000");
		helper.succeedWhen(() -> {
			long streaked = BlockPos.betweenClosedStream(new BlockPos(0, 1, 0), new BlockPos(8, 4, 8))
				.filter(pos -> helper.getBlockState(pos).is(Kind.COPPER.block())).count();
			BlockPos top = helper.absolutePos(new BlockPos(1, 6, 1));
			helper.assertTrue(streaked >= 3, streaked + " streaks; raining " + helper.getLevel().isRaining() + ", here "
				+ helper.getLevel().isRainingAt(top) + ", sky " + helper.getLevel().canSeeSky(top) + ", biome " + helper.getLevel().getBiome(top));
		});
	}
}
