package io.github.gr8monk3ys.sunfast.test;

import io.github.gr8monk3ys.sunfast.fade.FadeBlocks;
import io.github.gr8monk3ys.sunfast.fade.FadedWoolBlock;
import io.github.gr8monk3ys.sunfast.fade.Fading;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Design spec rules 1 to 4: fading in sunlight, wax, axes, dye, drops and the game rule. */
public class FadeGameTests {
	private static final BlockPos BLOCK = new BlockPos(1, 1, 1);
	/** Far more random ticks than one stage needs (about 22 on average), so a miss means it really can't fade. */
	private static final int TICKS = 1500;
	/** Lets the light engine catch up with blocks a test places before the sky check runs. */
	private static final int SETTLE = 10;

	private static Block wool(int stage) {
		return FadeBlocks.stage(DyeColor.RED, false, stage);
	}

	/** Random-ticks until the block changes; returns the new state, or the old one if it never did. */
	private static BlockState tickUntilChanged(GameTestHelper helper, BlockPos pos) {
		BlockState before = helper.getBlockState(pos);
		for (int i = 0; i < TICKS; i++) {
			helper.randomTick(pos);
			if (helper.getBlockState(pos) != before) {
				break;
			}
		}

		return helper.getBlockState(pos);
	}

	private static void assertStaysAfterTicks(GameTestHelper helper, BlockPos pos, String why) {
		BlockState before = helper.getBlockState(pos);
		for (int i = 0; i < TICKS; i++) {
			helper.randomTick(pos);
		}

		helper.assertTrue(helper.getBlockState(pos) == before, why + ": " + before + " became " + helper.getBlockState(pos));
	}

	/** The game only ever ticks a block by itself if its state says so, and asks that once, when the block is registered. */
	@GameTest
	public void everyBlockThatCanStillFadeTicksByItself(GameTestHelper helper) {
		for (DyeColor colour : DyeColor.values()) {
			for (boolean carpet : new boolean[] {false, true}) {
				for (int stage = 0; stage <= FadeBlocks.LAST_STAGE; stage++) {
					for (BlockState state : FadeBlocks.stage(colour, carpet, stage).getStateDefinition().getPossibleStates()) {
						helper.assertValueEqual(state.isRandomlyTicking(), Fading.canStillFade(state), "whether " + state + " ticks");
					}
				}
			}
		}

		helper.succeed();
	}

	@GameTest(environment = "sunfast-test:sunny", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void woolFadesStageByStageInTheSunAndStopsAtPale(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.assertTrue(Blocks.WOOL.pick(DyeColor.RED).defaultBlockState().isRandomlyTicking(), "vanilla red wool should tick randomly");
		helper.assertFalse(Blocks.STONE.defaultBlockState().isRandomlyTicking(), "stone should not tick randomly");
		helper.setBlock(BLOCK, wool(0));
		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY, "a clear day", () -> {
			for (int stage = 1; stage <= FadeBlocks.LAST_STAGE; stage++) {
				BlockState after = tickUntilChanged(helper, BLOCK);
				helper.assertTrue(after.is(wool(stage)), "expected stage " + stage + " but got " + after);
			}

			helper.assertFalse(Fading.canStillFade(helper.getBlockState(BLOCK)), "pale wool should not fade further");
			assertStaysAfterTicks(helper, BLOCK, "pale wool in the sun");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:sunny", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void carpetFadesToo(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, Blocks.CARPET.pick(DyeColor.BLUE));
		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY, "a clear day", () -> {
			BlockState after = tickUntilChanged(helper, BLOCK);
			helper.assertTrue(after.is(FadeBlocks.stage(DyeColor.BLUE, true, 1)), "blue carpet became " + after);
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:sunny", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void aRoofKeepsTheColour(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, wool(0));
		helper.setBlock(BLOCK.above(3), Blocks.OAK_SLAB);
		BlockPos above = helper.absolutePos(BLOCK).above();
		// Some performance mods update sky light lazily, so wait until the roof's shade has reached the wool.
		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY.and(level -> !level.canSeeSky(above)), "a clear day under the roof", () -> {
			assertStaysAfterTicks(helper, BLOCK, "wool under a slab");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:no_fade_speed", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void aFadeSpeedOfZeroStopsFading(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, wool(0));
		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY, "a clear day", () -> {
			assertStaysAfterTicks(helper, BLOCK, "wool at fade speed 0");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:night", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void nothingFadesAtNight(GameTestHelper helper) {
		helper.setTime(18000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, wool(1));
		Sky.after(helper, SETTLE, Sky.NIGHT, "night", () -> {
			assertStaysAfterTicks(helper, BLOCK, "wool at night");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:rain", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void nothingFadesInTheRain(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, wool(0));
		Sky.weather(helper, "rain");
		Sky.after(helper, SETTLE, Sky.RAIN, "rainy", () -> {
			assertStaysAfterTicks(helper, BLOCK, "wool in the rain");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:no_fading", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void theGameRuleTurnsFadingOff(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		helper.setBlock(BLOCK, wool(0));
		helper.setBlock(BLOCK.east(2), wool(2));
		// Rain left over from another test would keep the colour too, and hide a broken rule.
		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY, "a clear day", () -> {
			assertStaysAfterTicks(helper, BLOCK, "vanilla wool with fading off");
			assertStaysAfterTicks(helper, BLOCK.east(2), "bleached wool with fading off");
			helper.succeed();
		});
	}

	@GameTest(environment = "sunfast-test:sunny", skyAccess = true, maxTicks = Sky.MAX_WAIT + 50)
	public void honeycombWaxesEveryStageAndWaxedWoolKeepsItsColour(GameTestHelper helper) {
		helper.setTime(6000); // test environments set weather and rules; the clock is set here
		for (int stage = 0; stage < FadeBlocks.LAST_STAGE; stage++) {
			helper.setBlock(BLOCK.east(stage * 2), wool(stage));
		}

		ItemStack honeycomb = new ItemStack(Items.HONEYCOMB, 8);
		ServerPlayer player = Use.holding(helper, GameType.SURVIVAL, honeycomb);
		for (int stage = 0; stage < FadeBlocks.LAST_STAGE; stage++) {
			Use.rightClick(helper, player, BLOCK.east(stage * 2));
		}

		helper.assertValueEqual(honeycomb.getCount(), 8 - FadeBlocks.LAST_STAGE, "honeycomb left");
		helper.assertTrue(helper.getBlockState(BLOCK).is(FadeBlocks.waxedFresh(DyeColor.RED, false)), "waxed vanilla wool is " + helper.getBlockState(BLOCK));
		for (int stage = 1; stage < FadeBlocks.LAST_STAGE; stage++) {
			BlockState state = helper.getBlockState(BLOCK.east(stage * 2));
			helper.assertTrue(state.is(wool(stage)) && state.getValue(FadedWoolBlock.WAXED), "stage " + stage + " after wax is " + state);
		}

		Sky.weather(helper, "clear");
		Sky.after(helper, SETTLE, Sky.CLEAR_DAY, "a clear day", () -> {
			for (int stage = 0; stage < FadeBlocks.LAST_STAGE; stage++) {
				helper.assertFalse(helper.getBlockState(BLOCK.east(stage * 2)).isRandomlyTicking(), "waxed stage " + stage + " should not tick");
				assertStaysAfterTicks(helper, BLOCK.east(stage * 2), "waxed stage " + stage);
			}

			helper.succeed();
		});
	}

	@GameTest
	public void anAxeScrapesTheWaxOff(GameTestHelper helper) {
		helper.setBlock(BLOCK, FadeBlocks.waxedFresh(DyeColor.RED, false));
		helper.setBlock(BLOCK.east(2), wool(2).defaultBlockState().setValue(FadedWoolBlock.WAXED, true));
		helper.setBlock(BLOCK.east(4), wool(1));
		ItemStack axe = new ItemStack(Items.IRON_AXE);
		ServerPlayer player = Use.holding(helper, GameType.SURVIVAL, axe);

		Use.rightClick(helper, player, BLOCK);
		Use.rightClick(helper, player, BLOCK.east(2));
		Use.rightClick(helper, player, BLOCK.east(4));

		helper.assertBlockPresent(wool(0), BLOCK);
		helper.assertBlockState(BLOCK.east(2), wool(2).defaultBlockState());
		helper.assertBlockState(BLOCK.east(4), wool(1).defaultBlockState());
		helper.assertValueEqual(axe.getDamageValue(), 2, "axe damage");
		helper.succeed();
	}

	@GameTest
	public void dyeOfTheSameColourRestoresAndOtherDyeDoesNot(GameTestHelper helper) {
		helper.setBlock(BLOCK, wool(3));
		helper.setBlock(BLOCK.east(2), wool(2).defaultBlockState().setValue(FadedWoolBlock.WAXED, true));
		helper.setBlock(BLOCK.east(4), wool(1));
		ItemStack red = new ItemStack(Items.DYE.pick(DyeColor.RED), 4);
		ServerPlayer player = Use.holding(helper, GameType.SURVIVAL, red);
		Use.rightClick(helper, player, BLOCK);
		Use.rightClick(helper, player, BLOCK.east(2));
		ServerPlayer other = Use.holding(helper, GameType.SURVIVAL, new ItemStack(Items.DYE.pick(DyeColor.BLUE), 4));
		Use.rightClick(helper, other, BLOCK.east(4));

		helper.assertBlockPresent(wool(0), BLOCK);
		helper.assertBlockPresent(FadeBlocks.waxedFresh(DyeColor.RED, false), BLOCK.east(2));
		helper.assertBlockPresent(wool(1), BLOCK.east(4));
		helper.assertValueEqual(red.getCount(), 2, "red dye left");
		helper.assertValueEqual(other.getMainHandItem().getCount(), 4, "blue dye left");
		helper.succeed();
	}

	@GameTest
	public void adventurePlayersCannotWax(GameTestHelper helper) {
		helper.setBlock(BLOCK, wool(1));
		ItemStack honeycomb = new ItemStack(Items.HONEYCOMB, 2);
		Use.rightClick(helper, Use.holding(helper, GameType.ADVENTURE, honeycomb), BLOCK);
		helper.assertBlockState(BLOCK, wool(1).defaultBlockState());
		helper.assertValueEqual(honeycomb.getCount(), 2, "honeycomb left");
		helper.succeed();
	}

	@GameTest
	public void miningKeepsTheStage(GameTestHelper helper) {
		helper.setBlock(BLOCK, wool(2));
		helper.setBlock(BLOCK.east(2), FadeBlocks.stage(DyeColor.LIME, true, 3));
		helper.setBlock(BLOCK.east(4), FadeBlocks.waxedFresh(DyeColor.CYAN, false));
		helper.getLevel().destroyBlock(helper.absolutePos(BLOCK), true);
		helper.getLevel().destroyBlock(helper.absolutePos(BLOCK.east(2)), true);
		helper.getLevel().destroyBlock(helper.absolutePos(BLOCK.east(4)), true);
		helper.succeedWhen(() -> {
			helper.assertItemEntityPresent(wool(2).asItem(), BLOCK, 1.5);
			helper.assertItemEntityPresent(FadeBlocks.stage(DyeColor.LIME, true, 3).asItem(), BLOCK.east(2), 1.5);
			helper.assertItemEntityPresent(FadeBlocks.waxedFresh(DyeColor.CYAN, false).asItem(), BLOCK.east(4), 1.5);
		});
	}

	@GameTest
	public void twoFadedWoolMakeThreeCarpetsOfTheSameStage(GameTestHelper helper) {
		var level = helper.getLevel();
		for (DyeColor colour : DyeColor.values()) {
			for (int stage = 1; stage <= FadeBlocks.LAST_STAGE; stage++) {
				ItemStack wool = new ItemStack(FadeBlocks.stage(colour, false, stage));
				var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, java.util.List.of(wool.copy(), wool.copy()));
				var recipe = level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
				helper.assertTrue(recipe.isPresent(), "no carpet recipe for " + wool);
				ItemStack result = recipe.get().value().assemble(input);
				helper.assertTrue(result.is(FadeBlocks.stage(colour, true, stage).asItem()) && result.getCount() == 3, wool + " made " + result);
			}
		}

		helper.succeed();
	}

	@GameTest
	public void everyColourHasEveryStage(GameTestHelper helper) {
		for (DyeColor colour : DyeColor.values()) {
			for (boolean carpet : new boolean[] {false, true}) {
				helper.assertValueEqual(FadeBlocks.family(colour, carpet).stream().distinct().count(), (long) FadeBlocks.LAST_STAGE + 2, colour + " family size");
				for (Block block : FadeBlocks.family(colour, carpet)) {
					FadeBlocks.Kind kind = FadeBlocks.kind(block);
					helper.assertTrue(kind != null && kind.colour() == colour && kind.carpet() == carpet, block + " is " + kind);
				}
			}
		}

		helper.succeed();
	}
}
