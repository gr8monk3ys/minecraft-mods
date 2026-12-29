package io.github.gr8monk3ys.hitchhikers.test;

import io.github.gr8monk3ys.hitchhikers.logic.Odds;
import io.github.gr8monk3ys.hitchhikers.seed.Coats;
import io.github.gr8monk3ys.hitchhikers.seed.Sowing;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Design spec rules 1 to 7, on a strip of grass 20 long and 9 wide. */
public class SeedGameTests {
	private static final String MEADOW = "hitchhikers-test:meadow";
	private static final BlockPos SPOT = new BlockPos(10, 1, 4);

	private static BlockState poppy() {
		return Blocks.POPPY.defaultBlockState();
	}

	private static void sprout(GameTestHelper helper) {
		Sowing.sprout(helper.getLevel(), helper.getLevel().getGameTime() + Odds.SPROUT_LEAST + Odds.SPROUT_SPREAD);
	}

	@GameTest(structure = MEADOW)
	public void aFleeceHoldsFourSeedsAShornOneOneAndAChickenNone(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Sheep sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, SPOT);
		for (int i = 0; i < 10; i++) {
			Coats.stick(level, sheep, poppy());
		}

		helper.assertValueEqual(Coats.seeds(sheep).size(), Odds.FLEECE, "seeds in a fleece");
		sheep.setSheared(true);
		helper.assertValueEqual(Coats.room(sheep), Odds.SHORN, "room on a shorn sheep");
		helper.assertValueEqual(Coats.room(helper.spawnWithNoFreeWill(EntityTypes.COW, SPOT)), Odds.COAT, "room on a cow");
		Animal chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, SPOT);
		helper.assertFalse(Coats.stick(level, chicken, poppy()), "a seed stuck to a chicken");
		helper.succeed();
	}

	@GameTest(structure = MEADOW)
	public void aFallenSeedComesUpLaterAndTallGrassSowsShort(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Sheep sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, SPOT);
		Coats.stick(level, sheep, poppy());
		Coats.stick(level, sheep, Blocks.TALL_GRASS.defaultBlockState());
		helper.assertValueEqual(Coats.seeds(sheep), List.of(Blocks.POPPY, Blocks.SHORT_GRASS), "seeds");
		helper.assertTrue(Coats.fall(level, sheep), "the seed would not fall on grass");
		helper.assertValueEqual(Coats.seeds(sheep), List.of(Blocks.SHORT_GRASS), "the oldest seed falls first");
		helper.assertBlockPresent(Blocks.AIR, SPOT);
		Sowing.sprout(level, level.getGameTime() + Odds.SPROUT_LEAST - 1);
		helper.assertBlockPresent(Blocks.AIR, SPOT);
		sprout(helper);
		helper.assertBlockPresent(Blocks.POPPY, SPOT);
		helper.succeed();
	}

	@GameTest(structure = MEADOW)
	public void tallFlowersComeUpWhole(GameTestHelper helper) {
		helper.assertTrue(Sowing.sow(helper.getLevel(), helper.absolutePos(SPOT), Blocks.SUNFLOWER), "a sunflower should take");
		sprout(helper);
		helper.assertBlockPresent(Blocks.SUNFLOWER, SPOT);
		helper.assertBlockPresent(Blocks.SUNFLOWER, SPOT.above());
		helper.succeed();
	}

	@GameTest(structure = MEADOW)
	public void fieldsPathsStoneAndOccupiedSpotsTakeNoSeeds(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos at = helper.absolutePos(SPOT);
		for (Block ground : new Block[] {Blocks.FARMLAND, Blocks.DIRT_PATH, Blocks.STONE, Blocks.SAND}) {
			helper.setBlock(SPOT.below(), ground);
			helper.assertFalse(Sowing.sow(level, at, Blocks.POPPY), ground + " took a seed");
		}

		helper.setBlock(SPOT.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(SPOT, Blocks.TORCH);
		helper.assertFalse(Sowing.sow(level, at, Blocks.POPPY), "a seed took where a torch stands");
		helper.setBlock(SPOT, Blocks.AIR);
		helper.assertTrue(Sowing.sow(level, at, Blocks.POPPY), "grass should take a seed");
		helper.assertFalse(Sowing.sow(level, at, Blocks.DANDELION), "two seeds took in one spot");
		// Something built on the spot before the seed came up wins.
		helper.setBlock(SPOT, Blocks.OAK_PLANKS);
		sprout(helper);
		helper.assertBlockPresent(Blocks.OAK_PLANKS, SPOT);
		helper.setBlock(SPOT, Blocks.AIR);
		sprout(helper);
		helper.assertBlockPresent(Blocks.AIR, SPOT);
		helper.succeed();
	}

	/** The guard against a world overgrown: once an area holds its share, seeds stay in the coat. */
	@GameTest(structure = MEADOW, environment = "hitchhikers-test:three_per_area")
	public void anAreaTakesOnlySoManyPlants(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.setBlock(SPOT.offset(2, 0, 2), Blocks.DANDELION);
		helper.assertTrue(Sowing.sow(level, helper.absolutePos(SPOT), Blocks.POPPY), "the second plant");
		helper.assertTrue(Sowing.sow(level, helper.absolutePos(SPOT.east()), Blocks.POPPY), "the third plant");
		Sheep sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, SPOT.west());
		Coats.stick(level, sheep, poppy());
		helper.assertFalse(Coats.fall(level, sheep), "a fourth plant took in an area of three");
		helper.assertValueEqual(Coats.seeds(sheep).size(), 1, "seeds still in the coat");
		sprout(helper);
		helper.assertFalse(Sowing.sow(level, helper.absolutePos(SPOT.west()), Blocks.POPPY), "still three once they are up");
		helper.succeed();
	}

	@GameTest(structure = MEADOW)
	public void brushingCombsEverySeedOut(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Sheep sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, SPOT);
		Coats.stick(level, sheep, poppy());
		Coats.stick(level, sheep, Blocks.CORNFLOWER.defaultBlockState());
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		ItemStack brush = new ItemStack(Items.BRUSH);
		player.setItemInHand(InteractionHand.MAIN_HAND, brush);
		InteractionResult result = UseEntityCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, sheep, null);
		helper.assertTrue(result.consumesAction(), "the brush did nothing");
		helper.assertItemEntityPresent(Items.POPPY, SPOT, 2.0);
		helper.assertItemEntityPresent(Items.CORNFLOWER, SPOT, 2.0);
		helper.assertTrue(Coats.seeds(sheep).isEmpty(), "seeds left after brushing");
		helper.assertValueEqual(brush.getDamageValue(), 1, "wear on the brush");
		result = UseEntityCallback.EVENT.invoker().interact(player, level, InteractionHand.MAIN_HAND, sheep, null);
		helper.assertFalse(result.consumesAction(), "brushing a clean sheep should be left to the game");
		helper.succeed();
	}

	/** Nothing but walking: a sheep pushed up and down a strip of flowers fills its fleece, and one in a pen does not. */
	@GameTest(structure = MEADOW, maxTicks = 2400)
	public void walkingThroughFlowersFillsTheFleece(GameTestHelper helper) {
		for (int x = 2; x <= 17; x++) {
			helper.setBlock(new BlockPos(x, 1, 4), Blocks.POPPY);
		}

		Sheep walker = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new BlockPos(2, 1, 4));
		// Out of the walker's way, or it would be pushed along too.
		helper.setBlock(new BlockPos(10, 1, 1), Blocks.POPPY);
		Sheep still = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new BlockPos(10, 1, 1));
		int[] step = {0};
		helper.onEachTick(() -> {
			double x = 2.5 + Math.abs(step[0]++ % 300 - 150) * 0.1;
			BlockPos origin = helper.absolutePos(BlockPos.ZERO);
			walker.setPos(origin.getX() + x, origin.getY() + 1, origin.getZ() + 4.5);
		});
		helper.succeedWhen(() -> {
			helper.assertValueEqual(Coats.seeds(walker).size(), Odds.FLEECE, "seeds on the walker");
			helper.assertTrue(Coats.seeds(still).isEmpty(), "seeds on a sheep that stood still");
		});
	}

	@GameTest(structure = MEADOW, environment = "hitchhikers-test:off", maxTicks = 700)
	public void theGameRuleTurnsItOff(GameTestHelper helper) {
		helper.setBlock(new BlockPos(5, 1, 4), Blocks.POPPY);
		helper.setBlock(new BlockPos(6, 1, 4), Blocks.POPPY);
		Sheep sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new BlockPos(5, 1, 4));
		helper.onEachTick(() -> {
			BlockPos origin = helper.absolutePos(BlockPos.ZERO);
			sheep.setPos(origin.getX() + 5.5 + (helper.getTick() / 20 % 2), origin.getY() + 1, origin.getZ() + 4.5);
		});
		helper.runAfterDelay(600, () -> {
			helper.assertTrue(Coats.seeds(sheep).isEmpty(), "seeds stuck with the rule off");
			helper.succeed();
		});
	}
}
