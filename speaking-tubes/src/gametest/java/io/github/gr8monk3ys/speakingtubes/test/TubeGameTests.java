package io.github.gr8monk3ys.speakingtubes.test;

import static io.github.gr8monk3ys.speakingtubes.test.Tubes.*;

import io.github.gr8monk3ys.speakingtubes.network.Loudness;
import io.github.gr8monk3ys.speakingtubes.network.TubeSearch;
import io.github.gr8monk3ys.speakingtubes.relay.LevelTubeView;
import io.github.gr8monk3ys.speakingtubes.tube.TubeBlock;
import io.github.gr8monk3ys.speakingtubes.tube.TubeFeature;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TubeGameTests {
	private static final Logger LOGGER = LoggerFactory.getLogger("speakingtubes-test");

	@GameTest(structure = "speakingtubes-test:long")
	public void tubesInALineConnectAndItsEndsAreMouths(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 5);
		BlockState first = helper.getBlockState(new BlockPos(1, Y, Z));
		BlockState middle = helper.getBlockState(new BlockPos(3, Y, Z));
		BlockState last = helper.getBlockState(new BlockPos(5, Y, Z));
		helper.assertTrue(TubeBlock.isConnected(first, Direction.EAST) && !TubeBlock.isConnected(first, Direction.WEST), "first tube " + first);
		helper.assertTrue(TubeBlock.isConnected(middle, Direction.EAST) && TubeBlock.isConnected(middle, Direction.WEST), "middle tube " + middle);
		helper.assertTrue(TubeBlock.isMouth(first) && TubeBlock.isMouth(last) && !TubeBlock.isMouth(middle), "mouths");

		helper.setBlock(new BlockPos(3, Y, Z), net.minecraft.world.level.block.Blocks.AIR);
		helper.assertFalse(TubeBlock.isConnected(helper.getBlockState(new BlockPos(2, Y, Z)), Direction.EAST), "a tube still connects to a removed one");
		helper.assertTrue(TubeBlock.isMouth(helper.getBlockState(new BlockPos(2, Y, Z))), "a cut line's new end is a mouth");
		helper.succeed();
	}

	@GameTest
	public void unwaxedTubesAgeAndKeepTheirConnections(GameTestHelper helper) {
		BlockPos a = new BlockPos(1, 1, 1);
		BlockPos b = new BlockPos(2, 1, 1);
		helper.setBlock(a, weathering(WeatherState.UNAFFECTED));
		helper.setBlock(b, weathering(WeatherState.UNAFFECTED));
		for (int i = 0; i < 50_000 && helper.getBlockState(a).getBlock() == weathering(WeatherState.UNAFFECTED); i++) {
			helper.randomTick(a);
		}

		BlockState aged = helper.getBlockState(a);
		helper.assertTrue(aged.getBlock() == weathering(WeatherState.EXPOSED), "after many random ticks the tube is " + aged);
		helper.assertTrue(TubeBlock.isConnected(aged, Direction.EAST), "aging dropped the tube's connection");
		helper.succeed();
	}

	@GameTest
	public void waxedTubesNeverAge(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, waxed(WeatherState.UNAFFECTED));
		for (int i = 0; i < 20_000; i++) {
			helper.randomTick(pos);
		}

		helper.assertTrue(helper.getBlockState(pos).getBlock() == waxed(WeatherState.UNAFFECTED), "a waxed tube aged");
		helper.succeed();
	}

	@GameTest
	public void honeycombWaxesAndAnAxeScrapes(GameTestHelper helper) {
		for (WeatherState state : WeatherState.values()) {
			Block plain = weathering(state);
			Optional<BlockState> waxedState = HoneycombItem.getWaxed(plain.defaultBlockState());
			helper.assertTrue(waxedState.isPresent() && waxedState.get().getBlock() == waxed(state), "honeycomb on " + plain);
			if (state != WeatherState.UNAFFECTED) {
				Optional<Block> scraped = WeatheringCopper.getPrevious(plain);
				helper.assertTrue(scraped.isPresent() && scraped.get() == weathering(WeatherState.values()[state.ordinal() - 1]), "axe on " + plain);
			}
		}

		helper.succeed();
	}

	@GameTest
	public void threeCopperIngotsMakeSixTubes(GameTestHelper helper) {
		ItemStack ingot = new ItemStack(Items.COPPER_INGOT);
		CraftingInput input = CraftingInput.of(3, 1, List.of(ingot.copy(), ingot.copy(), ingot.copy()));
		Optional<RecipeHolder<CraftingRecipe>> recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
		helper.assertTrue(recipe.isPresent(), "no recipe for three copper ingots in a row");
		ItemStack result = recipe.get().value().assemble(input);
		helper.assertTrue(result.is(TubeFeature.ITEMS.weathering().unaffected()) && result.getCount() == 6, "three copper ingots made " + result);
		helper.succeed();
	}

	/** A 10x10x10 block of tubes, a mouth on each side, searched again and again. The time is logged for the PR. */
	@GameTest(structure = "speakingtubes-test:cube", maxTicks = 200)
	public void aThousandTubeNetworkIsSearchedQuickly(GameTestHelper helper) {
		Block tube = waxed(WeatherState.UNAFFECTED);
		for (int x = 2; x < 12; x++) {
			for (int y = 2; y < 12; y++) {
				for (int z = 2; z < 12; z++) {
					helper.setBlock(new BlockPos(x, y, z), tube);
				}
			}
		}

		BlockPos in = new BlockPos(1, 6, 6);
		BlockPos out = new BlockPos(12, 6, 6);
		helper.setBlock(in, tube);
		helper.setBlock(out, tube);
		LevelTubeView view = new LevelTubeView(helper.getLevel());
		BlockPos start = helper.absolutePos(in);
		int runs = 200;
		long began = System.nanoTime();
		TubeSearch.Result<BlockPos> result = null;
		for (int i = 0; i < runs; i++) {
			result = TubeSearch.mouthsReachable(view, start, Loudness.QUIET, 2048);
		}

		double micros = (System.nanoTime() - began) / 1000.0 / runs;
		LOGGER.info("Speaking Tubes performance: one search over a {}-tube network took {} microseconds on average ({} runs)",
			result.visited(), String.format("%.1f", micros), runs);
		helper.assertTrue(result.mouths().containsKey(helper.absolutePos(out)), "the search did not reach the far mouth: " + result);
		helper.assertTrue(micros < 5_000, "one search took " + micros + " microseconds");
		helper.succeed();
	}
}
