package io.github.gr8monk3ys.sunfast.test;

import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import io.github.gr8monk3ys.sunfast.north.SunnySnow;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.VinesFeature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Design spec rules 10 to 12: growths favour north faces, sunny south-facing snow thins, and the rule turns it off. */
public class NorthGameTests {
	/** An air cell with stone to its north and south, so a growth there can take either wall. */
	private static final BlockPos CELL = new BlockPos(2, 2, 2);
	private static final int TRIES = 600;

	/** Counts of growths on the wall's north face (north of the south wall) and on its south face. */
	private record Faces(int north, int south) {
	}

	private static void walls(GameTestHelper helper, Block wall) {
		helper.setBlock(CELL.north(), wall);
		helper.setBlock(CELL.south(), wall);
	}

	/** Runs a world generation feature at the cell many times and counts which wall face it covered. */
	private static Faces generate(GameTestHelper helper, Placer placer) {
		ServerLevel level = helper.getLevel();
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		RandomSource random = RandomSource.create(20261213L);
		BlockPos cell = helper.absolutePos(CELL);
		int north = 0;
		int south = 0;
		for (int i = 0; i < TRIES; i++) {
			level.setBlock(cell, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			placer.place(level, generator, random, cell);
			BlockState state = level.getBlockState(cell);
			// A growth attached southward sits on the south wall's north face, and the other way round.
			if (covers(state, Direction.SOUTH)) {
				north++;
			}

			if (covers(state, Direction.NORTH)) {
				south++;
			}
		}

		level.setBlock(cell, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		return new Faces(north, south);
	}

	private static boolean covers(BlockState state, Direction attachment) {
		if (state.getBlock() instanceof VineBlock) {
			return state.getValue(VineBlock.getPropertyForFace(attachment));
		}

		return state.getBlock() instanceof MultifaceBlock && MultifaceBlock.hasFace(state, attachment);
	}

	@FunctionalInterface
	private interface Placer {
		void place(ServerLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin);
	}

	private static Placer vines() {
		return (level, generator, random, origin) -> new VinesFeature().place(level, generator, random, origin);
	}

	private static Placer lichen(Block block) {
		MultifaceGrowthFeature feature = new MultifaceGrowthFeature(
			block, 1, false, false, true, 0.0F, HolderSet.direct(Block::builtInRegistryHolder, Blocks.STONE, Blocks.OAK_LOG)
		);
		return (level, generator, random, origin) -> feature.place(level, generator, random, origin);
	}

	@GameTest
	public void generatedVinesFavourNorthFaces(GameTestHelper helper) {
		walls(helper, Blocks.OAK_LOG);
		Faces faces = generate(helper, vines());
		// Vanilla always tries the north wall first, so without Sunfast every vine is on a south face.
		helper.assertTrue(faces.south() > 0 && faces.north() >= 1.5 * faces.south(), "vines on north faces vs south faces: " + faces);
		helper.succeed();
	}

	/** How many faces of nine pillars, 7 high, a growth covered on each side. */
	private record Sides(int north, int south, int east, int west) {
	}

	/** Runs a feature all over a grove of pillars, over and over and without clearing, as world generation does. */
	private static Sides grow(GameTestHelper helper, Block pillar, Block growth, Placer placer) {
		for (int x = 1; x <= 5; x += 2) {
			for (int z = 1; z <= 5; z += 2) {
				for (int y = 1; y <= 7; y++) {
					helper.setBlock(new BlockPos(x, y, z), pillar);
				}
			}
		}

		ServerLevel level = helper.getLevel();
		RandomSource random = RandomSource.create(20261222L);
		for (int i = 0; i < 6000; i++) {
			BlockPos origin = new BlockPos(random.nextInt(7), 1 + random.nextInt(7), random.nextInt(7));
			placer.place(level, level.getChunkSource().getGenerator(), random, helper.absolutePos(origin));
		}

		int[] sides = new int[4];
		for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 6, 7, 6)) {
			BlockState state = helper.getBlockState(pos);
			if (state.is(growth)) {
				int side = 0;
				// Attached southward, it covers the north face of the pillar to its south, and so on round.
				for (Direction attachment : new Direction[] {Direction.SOUTH, Direction.NORTH, Direction.WEST, Direction.EAST}) {
					boolean covered = covers(state, attachment);
					sides[side++] += covered ? 1 : 0;
					helper.assertTrue(!covered || NorthMoss.keepFace(level, helper.absolutePos(pos), attachment, growth == NorthMoss.TRUNK_MOSS),
						"a growth reached a face it should have skipped, attached " + attachment + " at " + pos);
				}
			}
		}

		return new Sides(sides[0], sides[1], sides[2], sides[3]);
	}

	/** Jungle and swamp trees grow their own vines, which is most of the vines in a real world. */
	@GameTest
	public void vinesThatComeWithATreeFavourNorthFaces(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Set<BlockPos> logs = new LinkedHashSet<>();
		for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 7, 5)) {
			if (pos.getX() % 2 == 1 && pos.getZ() % 2 == 1) {
				logs.add(helper.absolutePos(pos));
			}
		}

		// Only noted down, not placed, so twenty tries offer every side of every log.
		Map<Direction, Set<BlockPos>> vines = new EnumMap<>(Direction.class);
		TreeDecorator.Context tree = new TreeDecorator.Context(level, (pos, state) -> Direction.Plane.HORIZONTAL.forEach(attachment -> {
			if (covers(state, attachment)) {
				vines.computeIfAbsent(attachment, a -> new HashSet<>()).add(pos.immutable());
			}
		}), RandomSource.create(20261222L), logs, Set.of(), Set.of());
		for (int i = 0; i < 20; i++) {
			TrunkVineDecorator.INSTANCE.place(tree);
		}

		int all = 0;
		for (Map.Entry<Direction, Set<BlockPos>> side : vines.entrySet()) {
			all += side.getValue().size();
			for (BlockPos pos : side.getValue()) {
				helper.assertTrue(NorthMoss.keepVine(level, pos, side.getKey()), "a tree's vine covers a side it should have skipped, attached " + side.getKey());
			}
		}

		helper.assertValueEqual(vines.getOrDefault(Direction.SOUTH, Set.of()).size(), logs.size(), "vines on north faces");
		helper.assertTrue(all < 4 * logs.size(), "no side was skipped");
		helper.succeed();
	}

	@GameTest
	public void generatedGlowLichenFavoursNorthFaces(GameTestHelper helper) {
		MultifaceGrowthFeature feature = new MultifaceGrowthFeature(
			Blocks.GLOW_LICHEN, 20, false, true, true, 0.5F, HolderSet.direct(Block::builtInRegistryHolder, Blocks.STONE)
		);
		Sides sides = grow(helper, Blocks.STONE, Blocks.GLOW_LICHEN, feature::place);
		helper.assertTrue(sides.south() > 0 && sides.north() > 1.5 * sides.south(), "lichen on each side of the pillars: " + sides);
		helper.succeed();
	}

	/** The feature the game registers, not a copy: a forest should show which way is north. */
	@GameTest
	public void trunkMossMostlyCoversNorthFaces(GameTestHelper helper) {
		Sides sides = grow(helper, Blocks.OAK_LOG, NorthMoss.TRUNK_MOSS, trunkMoss(helper)::place);
		int others = Math.max(sides.south(), Math.max(sides.east(), sides.west()));
		helper.assertTrue(sides.south() > 0 && sides.north() >= 2 * others && sides.north() > 40, "trunk moss on each side of the trunks: " + sides);
		helper.succeed();
	}

	private static Feature trunkMoss(GameTestHelper helper) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.FEATURE)
			.getValueOrThrow(ResourceKey.create(Registries.FEATURE, NorthMoss.PLACED_TRUNK_MOSS.identifier()));
	}

	@GameTest(environment = "sunfast-test:no_north_moss")
	public void theGameRuleRestoresVanillaGeneration(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		walls(helper, Blocks.OAK_LOG);
		Faces vineFaces = generate(helper, vines());
		helper.assertValueEqual(vineFaces.north(), 0, "vines on north faces with the rule off");
		walls(helper, Blocks.STONE);
		Faces lichenFaces = generate(helper, lichen(Blocks.GLOW_LICHEN));
		int total = lichenFaces.north() + lichenFaces.south();
		helper.assertTrue(lichenFaces.north() < 0.65 * total, "with the rule off lichen should pick either wall about evenly: " + lichenFaces);
		helper.succeed();
	}

	@GameTest(environment = "sunfast-test:no_north_moss")
	public void theGameRuleStopsTrunkMossGenerating(GameTestHelper helper) {
		walls(helper, Blocks.OAK_LOG);
		Faces faces = generate(helper, lichen(NorthMoss.TRUNK_MOSS));
		helper.assertValueEqual(faces.north() + faces.south(), 0, "trunk moss generated with sunfast:north_moss off");
		helper.succeed();
	}

	@GameTest
	public void trunkMossOnlyGrowsOnSides(GameTestHelper helper) {
		BlockState moss = NorthMoss.TRUNK_MOSS.defaultBlockState();
		helper.assertFalse(moss.hasProperty(MultifaceBlock.getFaceProperty(Direction.UP)), "trunk moss has an up face");
		helper.assertFalse(moss.hasProperty(MultifaceBlock.getFaceProperty(Direction.DOWN)), "trunk moss has a down face");
		helper.setBlock(CELL.south(), Blocks.OAK_LOG);
		helper.setBlock(CELL, moss.setValue(MultifaceBlock.getFaceProperty(Direction.SOUTH), true));
		helper.runAfterDelay(2, () -> {
			helper.assertBlockPresent(NorthMoss.TRUNK_MOSS, CELL);
			helper.destroyBlock(CELL.south());
			helper.runAfterDelay(2, () -> {
				helper.assertBlockNotPresent(NorthMoss.TRUNK_MOSS, CELL);
				helper.succeed();
			});
		});
	}

	private static void snowyPlains(GameTestHelper helper) {
		BlockPos from = helper.absolutePos(BlockPos.ZERO);
		BlockPos to = helper.absolutePos(new BlockPos(7, 7, 7));
		MinecraftServer server = helper.getLevel().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(
			from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ()));
	}

	/** Snow three layers deep on stone, with a stone wall on one side. */
	private static void snowAgainstWall(GameTestHelper helper, BlockPos snow, Direction wallSide) {
		helper.setBlock(snow.below(), Blocks.STONE);
		helper.setBlock(snow.relative(wallSide), Blocks.STONE);
		helper.setBlock(snow, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 3));
	}

	@GameTest(environment = "sunfast-test:sunny", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void sunThinsSouthFacingSnowAndSparesNorthFacingSnow(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		snowyPlains(helper);
		BlockPos southFacing = new BlockPos(1, 1, 2);
		BlockPos northFacing = new BlockPos(5, 1, 2);
		snowAgainstWall(helper, southFacing, Direction.NORTH);
		snowAgainstWall(helper, northFacing, Direction.SOUTH);
		Sky.weather(helper, "clear");
		Sky.after(helper, 10, Sky.CLEAR_DAY, "a clear day", () -> {
			helper.assertTrue(SunnySnow.facesSouth(helper.getLevel(), helper.absolutePos(southFacing)), "the first snow should face south");
			helper.assertFalse(SunnySnow.facesSouth(helper.getLevel(), helper.absolutePos(northFacing)), "the second snow should face north");
			for (int i = 0; i < 300; i++) {
				helper.randomTick(southFacing);
				helper.randomTick(northFacing);
			}

			BlockState thinned = helper.getBlockState(southFacing);
			helper.assertTrue(!thinned.is(Blocks.SNOW) || thinned.getValue(SnowLayerBlock.LAYERS) < 3, "south-facing snow after a sunny spell: " + thinned);
			helper.assertBlockState(northFacing, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 3));
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:no_north_moss", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void theGameRuleKeepsSouthFacingSnow(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		snowyPlains(helper);
		BlockPos southFacing = new BlockPos(1, 1, 2);
		snowAgainstWall(helper, southFacing, Direction.NORTH);
		// In rain left over from another test snow stays anyway, which would hide a broken rule.
		Sky.weather(helper, "clear");
		Sky.after(helper, 10, Sky.CLEAR_DAY, "a clear day", () -> {
			for (int i = 0; i < 300; i++) {
				helper.randomTick(southFacing);
			}

			helper.assertBlockState(southFacing, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 3));
			helper.succeed();
		});
	}

	@GameTest
	public void forestsAndTaigasGenerateTrunkMossAndPlainsDoNot(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		PlacedFeature placed = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getValueOrThrow(NorthMoss.PLACED_TRUNK_MOSS);
		for (ResourceKey<Biome> biome : java.util.List.of(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.TAIGA)) {
			helper.assertTrue(level.registryAccess().lookupOrThrow(Registries.BIOME).getValueOrThrow(biome).getGenerationSettings().hasFeature(placed),
				biome.identifier() + " should generate trunk moss");
		}

		helper.assertFalse(level.registryAccess().lookupOrThrow(Registries.BIOME).getValueOrThrow(Biomes.PLAINS).getGenerationSettings().hasFeature(placed),
			"plains should not generate trunk moss");
		helper.succeed();
	}

	@GameTest
	public void theTrunkMossFeatureFindsANearbyLog(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos log = new BlockPos(4, 1, 2);
		helper.setBlock(log, Blocks.OAK_LOG);
		helper.setBlock(log.above(), Blocks.OAK_LOG);
		// North of the trunk, where moss is always kept.
		boolean placed = trunkMoss(helper).place(level, level.getChunkSource().getGenerator(), RandomSource.create(1L), helper.absolutePos(log.north()));
		helper.assertTrue(placed, "the trunk moss feature placed nothing");
		helper.assertBlockPresent(NorthMoss.TRUNK_MOSS, log.north());
		helper.succeed();
	}

	private static int mossDropped(GameTestHelper helper, BlockState moss, ItemStack tool) {
		return Block.getDrops(moss, helper.getLevel(), helper.absolutePos(CELL), null, null, tool).stream()
			.filter(stack -> stack.is(NorthMoss.TRUNK_MOSS.asItem())).mapToInt(ItemStack::getCount).sum();
	}

	@GameTest
	public void onlyShearsTakeTrunkMossOneForEachFace(GameTestHelper helper) {
		BlockState moss = NorthMoss.TRUNK_MOSS.defaultBlockState()
			.setValue(MultifaceBlock.getFaceProperty(Direction.NORTH), true).setValue(MultifaceBlock.getFaceProperty(Direction.EAST), true);
		helper.assertValueEqual(mossDropped(helper, moss, new ItemStack(Items.SHEARS)), 2, "moss from two faces with shears");
		helper.assertValueEqual(mossDropped(helper, moss, ItemStack.EMPTY), 0, "moss taken by hand");
		helper.succeed();
	}
}
