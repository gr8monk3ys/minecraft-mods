package io.github.gr8monk3ys.seasoned.test;

import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningScores;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

// A smoker cooks in 100 ticks; master seasoning takes that to 70 (spec rule 3).
public class SmokerGameTests {
	private static final BlockPos COOKER = new BlockPos(1, 1, 1);
	private static final int INPUT = 0;
	private static final int FUEL = 1;
	private static final int OUTPUT = 2;
	private static final int VANILLA_TICKS = 100;
	private static final int MASTER_TICKS = 70;

	static AbstractFurnaceBlockEntity cooker(GameTestHelper helper, Block block, SeasoningScores scores) {
		helper.setBlock(COOKER, block);
		AbstractFurnaceBlockEntity cooker = helper.getBlockEntity(COOKER, AbstractFurnaceBlockEntity.class);
		// Scores first: the cook time is worked out when the ingredient goes in.
		SeasoningFeature.setScores(cooker, scores);
		return cooker;
	}

	static void load(AbstractFurnaceBlockEntity cooker, Item food, int count) {
		cooker.setItem(FUEL, new ItemStack(Items.COAL, 4));
		cooker.setItem(INPUT, new ItemStack(food, count));
	}

	@GameTest(maxTicks = MASTER_TICKS + 20)
	public void aMasterSmokerCooksFishFasterWithMoreSaturation(GameTestHelper helper) {
		AbstractFurnaceBlockEntity smoker = cooker(helper, Blocks.SMOKER, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		load(smoker, Items.COD, 1);

		helper.runAtTickTime(MASTER_TICKS - 5, () -> helper.assertTrue(smoker.getItem(OUTPUT).isEmpty(), "the cod shouldn't be done yet"));
		helper.runAtTickTime(MASTER_TICKS + 10, () -> {
			ItemStack cod = smoker.getItem(OUTPUT);
			helper.assertTrue(cod.is(Items.COOKED_COD), "cooked cod in the output, not " + cod);
			helper.assertValueEqual(SeasoningFeature.tierOf(cod), SeasoningTier.MASTER, "tier on the cod");
			helper.assertValueEqual(
				cod.get(net.minecraft.core.component.DataComponents.FOOD).saturation(),
				SeasoningTier.MASTER.saturation(CampfireGameTests.vanillaSaturation(Items.COOKED_COD)),
				"saturation");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = VANILLA_TICKS + 20)
	public void aFreshSmokerIsVanilla(GameTestHelper helper) {
		AbstractFurnaceBlockEntity smoker = cooker(helper, Blocks.SMOKER, SeasoningScores.EMPTY);
		load(smoker, Items.COD, 1);

		helper.runAtTickTime(VANILLA_TICKS - 5, () -> helper.assertTrue(smoker.getItem(OUTPUT).isEmpty(), "the cod shouldn't be done yet"));
		helper.runAtTickTime(VANILLA_TICKS + 10, () -> {
			ItemStack cod = smoker.getItem(OUTPUT);
			helper.assertTrue(cod.is(Items.COOKED_COD), "cooked cod in the output, not " + cod);
			helper.assertValueEqual(SeasoningFeature.tierOf(cod), SeasoningTier.NONE, "tier on the cod");
			helper.assertValueEqual(SeasoningFeature.scores(smoker).fish(), 1.0F, "fish score after one cod");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 2 * MASTER_TICKS + 20)
	public void sameTierFoodStacks(GameTestHelper helper) {
		AbstractFurnaceBlockEntity smoker = cooker(helper, Blocks.SMOKER, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		load(smoker, Items.COD, 2);
		helper.succeedWhen(() -> helper.assertValueEqual(smoker.getItem(OUTPUT).getCount(), 2, "master cod stacked in the output"));
	}

	// Spec rule 5: the output already holds lightly seasoned cod, so the new cod joins it instead of the smoker stalling.
	@GameTest(maxTicks = MASTER_TICKS + 20)
	public void aTierChangeDoesNotStallTheSmoker(GameTestHelper helper) {
		AbstractFurnaceBlockEntity smoker = cooker(helper, Blocks.SMOKER, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		ItemStack waiting = SeasoningFeature.season(new ItemStack(Items.COOKED_COD, 5), SeasoningTier.LIGHTLY);
		smoker.setItem(OUTPUT, waiting);
		load(smoker, Items.COD, 1);
		helper.succeedWhen(() -> {
			ItemStack output = smoker.getItem(OUTPUT);
			helper.assertValueEqual(output.getCount(), 6, "cod in the output");
			helper.assertValueEqual(SeasoningFeature.tierOf(output), SeasoningTier.LIGHTLY, "tier of the stack");
		});
	}

	@GameTest(maxTicks = VANILLA_TICKS + 20)
	public void cookingBeefWearsTheFishScore(GameTestHelper helper) {
		AbstractFurnaceBlockEntity smoker = cooker(helper, Blocks.SMOKER, new SeasoningScores(0, 100, 0, 0));
		load(smoker, Items.BEEF, 1);
		helper.succeedWhen(() -> {
			helper.assertTrue(smoker.getItem(OUTPUT).is(Items.COOKED_BEEF), "cooked beef in the output");
			SeasoningScores scores = SeasoningFeature.scores(smoker);
			helper.assertValueEqual(scores.meat(), 1.0F, "meat score");
			helper.assertTrue(Math.abs(scores.fish() - 99.0F) < 0.001F, "fish score should wear to 99, not " + scores.fish());
		});
	}

	@GameTest(maxTicks = 220)
	public void aFurnaceStaysVanilla(GameTestHelper helper) {
		AbstractFurnaceBlockEntity furnace = cooker(helper, Blocks.FURNACE, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		load(furnace, Items.COD, 1);
		helper.succeedWhen(() -> {
			ItemStack cod = furnace.getItem(OUTPUT);
			helper.assertTrue(cod.is(Items.COOKED_COD), "cooked cod in the output");
			helper.assertValueEqual(SeasoningFeature.tierOf(cod), SeasoningTier.NONE, "a furnace never seasons");
		});
	}
}
