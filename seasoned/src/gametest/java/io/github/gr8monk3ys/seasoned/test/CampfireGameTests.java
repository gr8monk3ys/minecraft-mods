package io.github.gr8monk3ys.seasoned.test;

import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningScores;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;

// A campfire cooks cod in 600 ticks; master seasoning takes that to 420 (spec rule 3).
public class CampfireGameTests {
	private static final BlockPos CAMPFIRE = new BlockPos(1, 1, 1);
	private static final int VANILLA_COD_TICKS = 600;
	private static final int MASTER_COD_TICKS = 420;

	static CampfireBlockEntity campfire(GameTestHelper helper) {
		helper.setBlock(CAMPFIRE, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
		return helper.getBlockEntity(CAMPFIRE, CampfireBlockEntity.class);
	}

	static void put(GameTestHelper helper, CampfireBlockEntity campfire, Item food) {
		helper.assertTrue(campfire.placeFood(helper.getLevel(), null, new ItemStack(food)), "the campfire should take " + food);
	}

	static List<ItemStack> dropped(GameTestHelper helper, Item item) {
		return helper.getEntities(EntityTypes.ITEM, CAMPFIRE, 3.0).stream()
			.map(ItemEntity::getItem)
			.filter(stack -> stack.is(item))
			.toList();
	}

	static float vanillaSaturation(Item item) {
		return new ItemStack(item).get(DataComponents.FOOD).saturation();
	}

	@GameTest(maxTicks = MASTER_COD_TICKS + 40)
	public void aMasterCampfireCooksFishInSeventyPercentOfTheTime(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		put(helper, campfire, Items.COD);

		helper.runAtTickTime(MASTER_COD_TICKS - 10, () -> helper.assertTrue(dropped(helper, Items.COOKED_COD).isEmpty(), "the cod shouldn't be done yet"));
		helper.runAtTickTime(MASTER_COD_TICKS + 20, () -> {
			List<ItemStack> cooked = dropped(helper, Items.COOKED_COD);
			helper.assertValueEqual(cooked.size(), 1, "cooked cod dropped");
			ItemStack cod = cooked.getFirst();
			helper.assertValueEqual(SeasoningFeature.tierOf(cod), SeasoningTier.MASTER, "tier on the cod");
			helper.assertValueEqual(cod.get(DataComponents.FOOD).saturation(), SeasoningTier.MASTER.saturation(vanillaSaturation(Items.COOKED_COD)), "saturation");
			helper.assertValueEqual(cod.get(DataComponents.FOOD).nutrition(), new ItemStack(Items.COOKED_COD).get(DataComponents.FOOD).nutrition(), "nutrition");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = VANILLA_COD_TICKS + 40)
	public void aFreshCampfireCooksAtVanillaSpeedAndLearns(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		put(helper, campfire, Items.COD);

		helper.runAtTickTime(VANILLA_COD_TICKS - 10, () -> helper.assertTrue(dropped(helper, Items.COOKED_COD).isEmpty(), "the cod shouldn't be done yet"));
		helper.runAtTickTime(VANILLA_COD_TICKS + 20, () -> {
			List<ItemStack> cooked = dropped(helper, Items.COOKED_COD);
			helper.assertValueEqual(cooked.size(), 1, "cooked cod dropped");
			helper.assertValueEqual(SeasoningFeature.tierOf(cooked.getFirst()), SeasoningTier.NONE, "tier on the cod");
			helper.assertValueEqual(cooked.getFirst().get(DataComponents.FOOD).saturation(), vanillaSaturation(Items.COOKED_COD), "saturation");
			helper.assertValueEqual(SeasoningFeature.scores(campfire).fish(), 1.0F, "fish score after one cod");
			helper.succeed();
		});
	}

	@GameTest
	public void aComparatorReadsTheBestTier(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		BlockPos pos = helper.absolutePos(CAMPFIRE);
		int[] expected = {0, 1, 2, 3};
		float[] scores = {0, 16, 64, 128};
		for (int i = 0; i < expected.length; i++) {
			SeasoningFeature.setScores(campfire, new SeasoningScores(scores[i], 0, 0, 0));
			int signal = helper.getBlockState(CAMPFIRE).getAnalogOutputSignal(helper.getLevel(), pos, Direction.NORTH);
			helper.assertValueEqual(signal, expected[i], "comparator signal at score " + scores[i]);
		}

		helper.succeed();
	}

	// Test areas land in whatever biome is there, and it doesn't rain in a desert, so rain tests make their area plains.
	static void plains(GameTestHelper helper) {
		BlockPos from = helper.absolutePos(CAMPFIRE).offset(-2, -1, -2);
		BlockPos to = helper.absolutePos(CAMPFIRE).offset(2, 6, 2);
		MinecraftServer server = helper.getLevel().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "fillbiome %d %d %d %d %d %d minecraft:plains".formatted(
			from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ()));
	}

	@GameTest(environment = "seasoned-test:rain", skyAccess = true, maxTicks = 130)
	public void rainStripsAnOpenCampfire(GameTestHelper helper) {
		plains(helper);
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(100, 0, 0, 0));
		BlockPos above = helper.absolutePos(CAMPFIRE).above();
		helper.succeedWhen(() -> helper.assertTrue(SeasoningFeature.scores(campfire).meat() < 100,
			"rain should have taken some meat seasoning (raining %s, sky %s, rain here %s, biome %s)".formatted(
				helper.getLevel().isRaining(),
				helper.getLevel().canSeeSky(above),
				helper.getLevel().isRainingAt(above),
				helper.getLevel().getBiome(above).unwrapKey().map(key -> key.identifier().toString()).orElse("?"))));
	}

	@GameTest(environment = "seasoned-test:rain", skyAccess = true, maxTicks = 120)
	public void aRoofKeepsTheRainOff(GameTestHelper helper) {
		plains(helper);
		CampfireBlockEntity campfire = campfire(helper);
		helper.setBlock(CAMPFIRE.above(3), Blocks.STONE);
		SeasoningFeature.setScores(campfire, new SeasoningScores(100, 0, 0, 0));
		helper.runAtTickTime(115, () -> {
			helper.assertValueEqual(SeasoningFeature.scores(campfire).meat(), 100.0F, "meat seasoning under a roof");
			helper.succeed();
		});
	}

	@GameTest(environment = "seasoned-test:seasoning_off", maxTicks = VANILLA_COD_TICKS + 40)
	public void theGameRuleTurnsItAllOff(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		put(helper, campfire, Items.COD);

		helper.runAtTickTime(VANILLA_COD_TICKS - 10, () -> helper.assertTrue(dropped(helper, Items.COOKED_COD).isEmpty(), "the cod shouldn't be done yet"));
		helper.runAtTickTime(VANILLA_COD_TICKS + 20, () -> {
			List<ItemStack> cooked = dropped(helper, Items.COOKED_COD);
			helper.assertValueEqual(cooked.size(), 1, "cooked cod dropped");
			helper.assertValueEqual(SeasoningFeature.tierOf(cooked.getFirst()), SeasoningTier.NONE, "tier on the cod");
			helper.assertValueEqual(SeasoningFeature.scores(campfire).fish(), SeasoningScores.CAP, "fish score doesn't move");
			helper.succeed();
		});
	}

	@GameTest
	public void breakingACampfireLosesItsSeasoning(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(0, 100, 0, 0));
		helper.setBlock(CAMPFIRE, Blocks.AIR);
		CampfireBlockEntity replaced = campfire(helper);
		helper.assertTrue(SeasoningFeature.scores(replaced).isEmpty(), "a new campfire starts unseasoned");
		helper.succeed();
	}
}
