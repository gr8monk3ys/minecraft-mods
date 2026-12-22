package io.github.gr8monk3ys.seasoned.test;

import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningScores;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;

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
		return helper.getEntities(EntityTypes.ITEM, CAMPFIRE, 4.0).stream()
			.map(ItemEntity::getItem)
			.filter(stack -> stack.is(item))
			.toList();
	}

	/** How long after the cook time a test waits for the dropped food before failing. */
	static final int DROP_GRACE = 60;

	/**
	 * Checks nothing has dropped 10 ticks before {@code readyTick}, then waits for the cooked food to drop and hands it
	 * to {@code check}. Polling, not one look at a fixed tick, because the dropped item can bounce and roll for a few
	 * ticks and a slow server can run a tick late.
	 */
	static void whenCooked(GameTestHelper helper, CampfireBlockEntity campfire, int readyTick, Item cooked, Consumer<List<ItemStack>> check) {
		helper.runAtTickTime(readyTick - 10, () -> {
			helper.assertTrue(dropped(helper, cooked).isEmpty(), "the food shouldn't be done yet");
			helper.runAfterDelay(10, () -> poll(helper, campfire, cooked, check, 0));
		});
	}

	private static void poll(GameTestHelper helper, CampfireBlockEntity campfire, Item cooked, Consumer<List<ItemStack>> check, int waited) {
		List<ItemStack> found = dropped(helper, cooked);
		if (!found.isEmpty()) {
			check.accept(found);
			return;
		}

		helper.assertTrue(waited < DROP_GRACE, "nothing dropped %d ticks after the cook time (lit %s, still on the fire %s)".formatted(
			waited, helper.getBlockState(CAMPFIRE).getValue(CampfireBlock.LIT), campfire.getItems().stream().filter(stack -> !stack.isEmpty()).toList()));
		helper.runAfterDelay(1, () -> poll(helper, campfire, cooked, check, waited + 1));
	}

	static float vanillaSaturation(Item item) {
		return new ItemStack(item).get(DataComponents.FOOD).saturation();
	}

	@GameTest(maxTicks = MASTER_COD_TICKS + DROP_GRACE + 20)
	public void aMasterCampfireCooksFishInSeventyPercentOfTheTime(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(0, SeasoningScores.CAP, 0, 0));
		put(helper, campfire, Items.COD);

		whenCooked(helper, campfire, MASTER_COD_TICKS, Items.COOKED_COD, cooked -> {
			helper.assertValueEqual(cooked.size(), 1, "cooked cod dropped");
			ItemStack cod = cooked.getFirst();
			helper.assertValueEqual(SeasoningFeature.tierOf(cod), SeasoningTier.MASTER, "tier on the cod");
			helper.assertValueEqual(cod.get(DataComponents.FOOD).saturation(), SeasoningTier.MASTER.saturation(vanillaSaturation(Items.COOKED_COD)), "saturation");
			helper.assertValueEqual(cod.get(DataComponents.FOOD).nutrition(), new ItemStack(Items.COOKED_COD).get(DataComponents.FOOD).nutrition(), "nutrition");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = VANILLA_COD_TICKS + DROP_GRACE + 20)
	public void aFreshCampfireCooksAtVanillaSpeedAndLearns(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		put(helper, campfire, Items.COD);

		whenCooked(helper, campfire, VANILLA_COD_TICKS, Items.COOKED_COD, cooked -> {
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

	@GameTest(environment = "seasoned-test:seasoning_off", maxTicks = VANILLA_COD_TICKS + DROP_GRACE + 20)
	public void theGameRuleTurnsItAllOff(GameTestHelper helper) {
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(0, 100, 0, 0));
		put(helper, campfire, Items.COD);

		whenCooked(helper, campfire, VANILLA_COD_TICKS, Items.COOKED_COD, cooked -> {
			helper.assertValueEqual(cooked.size(), 1, "cooked cod dropped");
			helper.assertValueEqual(SeasoningFeature.tierOf(cooked.getFirst()), SeasoningTier.NONE, "tier on the cod");
			helper.assertValueEqual(SeasoningFeature.scores(campfire).fish(), 100.0F, "fish score doesn't move");
			helper.succeed();
		});
	}

	@GameTest(environment = "seasoned-test:harmless_rain", skyAccess = true, maxTicks = 260)
	public void theRainRuleKeepsSeasoningInTheRain(GameTestHelper helper) {
		plains(helper);
		CampfireBlockEntity campfire = campfire(helper);
		SeasoningFeature.setScores(campfire, new SeasoningScores(100, 0, 0, 0));
		int[] wet = {0};
		helper.onEachTick(() -> {
			helper.assertValueEqual(SeasoningFeature.scores(campfire).meat(), 100.0F, "meat seasoning in rain that shouldn't strip it");
			// Longer than the 100 ticks between two rain checks.
			if (helper.getLevel().isRainingAt(helper.absolutePos(CAMPFIRE).above()) && ++wet[0] > 110) {
				helper.succeed();
			}
		});
	}

	/** Real comparators behind a lit and an unlit campfire: nothing but the campfires tells them the rule has changed. */
	@GameTest(environment = "seasoned-test:rule_toggled", maxTicks = 200)
	public void comparatorsFollowTheGameRuleOffAndOn(GameTestHelper helper) {
		BlockPos lit = new BlockPos(1, 1, 1);
		BlockPos unlit = new BlockPos(1, 1, 5);
		for (BlockPos fire : List.of(lit, unlit)) {
			helper.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, fire == lit));
			helper.setBlock(fire.east().below(), Blocks.STONE);
			helper.setBlock(fire.east(), Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.WEST));
			SeasoningFeature.setScores(helper.getBlockEntity(fire, CampfireBlockEntity.class), new SeasoningScores(SeasoningScores.CAP, 0, 0, 0));
		}

		helper.startSequence()
			.thenWaitUntil(() -> assertSignals(helper, 3, "with seasoning on", lit, unlit))
			.thenExecute(() -> setSeasoning(helper, false))
			.thenWaitUntil(() -> assertSignals(helper, 0, "after seasoning went off", lit, unlit))
			.thenExecute(() -> setSeasoning(helper, true))
			.thenWaitUntil(() -> assertSignals(helper, 3, "after seasoning came back on", lit, unlit))
			// The rule changes while the campfire's chunk is away: what loads is a new block entity with the saved scores.
			.thenExecute(() -> {
				setSeasoning(helper, false);
				reload(helper, lit);
				reload(helper, unlit);
			})
			.thenWaitUntil(() -> assertSignals(helper, 0, "after loading with seasoning off", lit, unlit))
			.thenExecute(() -> setSeasoning(helper, true))
			.thenSucceed();
	}

	private static void setSeasoning(GameTestHelper helper, boolean on) {
		helper.getLevel().getGameRules().set(SeasoningFeature.ENABLED, on, helper.getLevel().getServer());
	}

	private static void reload(GameTestHelper helper, BlockPos fire) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(fire);
		CompoundTag saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess()));
	}

	private static void assertSignals(GameTestHelper helper, int expected, String when, BlockPos... fires) {
		for (BlockPos fire : fires) {
			helper.assertValueEqual(helper.getBlockEntity(fire.east(), ComparatorBlockEntity.class).getOutputSignal(), expected, "comparator behind the campfire at " + fire + " " + when);
		}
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
