package io.github.gr8monk3ys.freshpour.test;

import io.github.gr8monk3ys.freshpour.pour.Heading;
import io.github.gr8monk3ys.freshpour.pour.PrintKind;
import io.github.gr8monk3ys.freshpour.pour.Prints;
import io.github.gr8monk3ys.freshpour.pour.PrintsBlock;
import io.github.gr8monk3ys.freshpour.pour.WetConcrete;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 7, in a yard 12 by 9 with a stone floor at y 0. */
public class PourGameTests {
	private static final String YARD = "freshpour-test:yard";
	private static final BlockPos SLAB = new BlockPos(5, 0, 4);

	private static Block powder(DyeColor colour) {
		return Blocks.CONCRETE_POWDER.pick(colour);
	}

	private static Block concrete(DyeColor colour) {
		return Blocks.CONCRETE.pick(colour);
	}

	private static boolean wet(GameTestHelper helper, BlockPos pos) {
		return WetConcrete.isWet(helper.getLevel(), helper.absolutePos(pos));
	}

	/** Sets concrete as a player would: powder first, then a splash of water beside it that goes away again. */
	private static void pour(GameTestHelper helper, BlockPos pos, DyeColor colour) {
		helper.setBlock(pos, powder(colour));
		helper.setBlock(pos.above(), Blocks.WATER);
		helper.setBlock(pos.above(), Blocks.AIR);
	}

	private static Heading print(GameTestHelper helper, BlockPos concrete, PrintKind kind) {
		BlockState state = helper.getBlockState(concrete.above());
		return state.is(Prints.PRINTS) ? state.getValue(PrintsBlock.heading(kind)) : Heading.NONE;
	}

	private static void stand(GameTestHelper helper, BlockPos pos, EntityType<?> type, float yaw) {
		Entity entity = type.create(helper.getLevel(), EntitySpawnReason.COMMAND);
		BlockPos at = helper.absolutePos(pos);
		entity.snapTo(at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, yaw, 0.0F);
		BlockState state = helper.getLevel().getBlockState(at);
		state.getBlock().stepOn(helper.getLevel(), at, state, entity);
	}

	@GameTest(structure = YARD)
	public void waterReachingPowderPoursIt(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.LIME);
		helper.assertBlockPresent(concrete(DyeColor.LIME), SLAB);
		helper.assertTrue(wet(helper, SLAB), "concrete that has just set should be wet");
		helper.setBlock(SLAB.east(), concrete(DyeColor.LIME));
		helper.assertFalse(wet(helper, SLAB.east()), "a block of finished concrete is dry");
		helper.succeed();
	}

	@GameTest(structure = YARD)
	public void powderPlacedByWaterIsWetToo(GameTestHelper helper) {
		helper.setBlock(SLAB, Blocks.AIR);
		helper.setBlock(SLAB.east(), Blocks.WATER);
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(powder(DyeColor.RED)));
		helper.assertTrue(player.getMainHandItem().getItem() instanceof BlockItem, "powder should be a block item");
		BlockPos beside = helper.absolutePos(SLAB.west());
		player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(beside).add(0.5, 0.0, 0.0), Direction.EAST, beside, false));
		helper.assertBlockPresent(concrete(DyeColor.RED), SLAB);
		helper.assertTrue(wet(helper, SLAB), "powder placed by water should set wet");
		helper.succeed();
	}

	@GameTest(structure = YARD, maxTicks = 100)
	public void powderDroppedIntoWaterIsWetToo(GameTestHelper helper) {
		helper.setBlock(SLAB.above(), Blocks.WATER);
		BlockPos high = SLAB.above(4);
		helper.setBlock(high, powder(DyeColor.BLUE));
		helper.succeedWhen(() -> {
			helper.assertBlockPresent(concrete(DyeColor.BLUE), SLAB.above());
			helper.assertTrue(wet(helper, SLAB.above()), "powder that fell into water should set wet");
			helper.assertEntityNotPresent(EntityTypes.FALLING_BLOCK);
		});
	}

	@GameTest(structure = YARD)
	public void eachWalkerLeavesItsOwnPrintPointingItsWay(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.WHITE);
		stand(helper, SLAB, EntityTypes.CAT, 180.0F);
		stand(helper, SLAB, EntityTypes.COW, -90.0F);
		stand(helper, SLAB, EntityTypes.CHICKEN, 90.0F);
		stand(helper, SLAB, EntityTypes.VILLAGER, 0.0F);
		helper.assertValueEqual(print(helper, SLAB, PrintKind.PAWS), Heading.NORTH, "cat");
		helper.assertValueEqual(print(helper, SLAB, PrintKind.HOOVES), Heading.EAST, "cow");
		helper.assertValueEqual(print(helper, SLAB, PrintKind.CLAWS), Heading.WEST, "chicken");
		helper.assertValueEqual(print(helper, SLAB, PrintKind.BOOTS), Heading.SOUTH, "villager");
		// The first of each kind stays as it was.
		stand(helper, SLAB, EntityTypes.WOLF, 0.0F);
		helper.assertValueEqual(print(helper, SLAB, PrintKind.PAWS), Heading.NORTH, "paws after a wolf went the other way");
		stand(helper, SLAB, EntityTypes.SLIME, 0.0F);
		helper.succeed();
	}

	@GameTest(structure = YARD, maxTicks = 400)
	public void aRealChickenWalksAcrossAndItsTrailStays(GameTestHelper helper) {
		for (int x = 4; x <= 7; x++) {
			pour(helper, new BlockPos(x, 0, 4), DyeColor.GRAY);
		}

		// Its own ideas about where to go are taken out, or it sometimes wandered off before it had crossed.
		var chicken = helper.spawnWithNoFreeWill(EntityTypes.CHICKEN, new BlockPos(2, 1, 4));
		helper.walkTo(chicken, new BlockPos(9, 1, 4), 1.0F);
		helper.succeedWhen(() -> {
			for (int x = 4; x <= 7; x++) {
				helper.assertTrue(print(helper, new BlockPos(x, 0, 4), PrintKind.CLAWS) != Heading.NONE,
					"no claw print at x " + x + "; the chicken is at " + chicken.position() + ", on the ground " + chicken.onGround());
			}
		});
	}

	@GameTest(structure = YARD)
	public void dryConcreteAndSneakingLeaveNothing(GameTestHelper helper) {
		helper.setBlock(SLAB, concrete(DyeColor.WHITE));
		stand(helper, SLAB, EntityTypes.COW, 0.0F);
		helper.assertBlockPresent(Blocks.AIR, SLAB.above());
		pour(helper, SLAB.east(), DyeColor.WHITE);
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		player.setShiftKeyDown(true);
		BlockPos at = helper.absolutePos(SLAB.east());
		BlockState state = helper.getLevel().getBlockState(at);
		state.getBlock().stepOn(helper.getLevel(), at, state, player);
		helper.assertBlockPresent(Blocks.AIR, SLAB.east().above());
		player.setShiftKeyDown(false);
		state.getBlock().stepOn(helper.getLevel(), at, state, player);
		helper.assertTrue(print(helper, SLAB.east(), PrintKind.BOOTS) != Heading.NONE, "a player should leave boot prints");
		helper.succeed();
	}

	@GameTest(structure = YARD)
	public void anEmptyHandLeavesAHandprint(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.PINK);
		stand(helper, SLAB, EntityTypes.CAT, 180.0F);
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		// The cat's prints are in the way of the crosshair, so the click lands on them.
		BlockPos at = helper.absolutePos(SLAB.above());
		player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atBottomCenterOf(at), Direction.UP, at, false));
		helper.assertTrue(print(helper, SLAB, PrintKind.HAND) != Heading.NONE, "no handprint");
		helper.assertTrue(print(helper, SLAB, PrintKind.PAWS) != Heading.NONE, "the paw prints went");
		helper.succeed();
	}

	@GameTest(structure = YARD, environment = "freshpour-test:quick", maxTicks = 100)
	public void itDriesAndThePrintsStay(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.BLACK);
		stand(helper, SLAB, EntityTypes.CAT, 0.0F);
		helper.runAfterDelay(45, () -> {
			helper.assertFalse(wet(helper, SLAB), "still wet after its two seconds");
			stand(helper, SLAB, EntityTypes.COW, 0.0F);
			helper.assertValueEqual(print(helper, SLAB, PrintKind.PAWS), Heading.SOUTH, "the cat's prints");
			helper.assertValueEqual(print(helper, SLAB, PrintKind.HOOVES), Heading.NONE, "hooves on dry concrete");
			helper.succeed();
		});
	}

	@GameTest(structure = YARD)
	public void printsGoWithTheirConcreteAndLetBlocksBePlaced(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.CYAN);
		stand(helper, SLAB, EntityTypes.CAT, 0.0F);
		helper.assertTrue(helper.getBlockState(SLAB.above()).canBeReplaced(), "prints should make way for a block placed on them");
		helper.setBlock(SLAB, Blocks.AIR);
		helper.assertBlockPresent(Blocks.AIR, SLAB.above());
		helper.succeed();
	}

	@GameTest(structure = YARD, environment = "freshpour-test:no_wet")
	public void theGameRuleTurnsItOff(GameTestHelper helper) {
		pour(helper, SLAB, DyeColor.WHITE);
		helper.assertFalse(wet(helper, SLAB), "wet with the rule at 0");
		stand(helper, SLAB, EntityTypes.CAT, 0.0F);
		helper.assertBlockPresent(Blocks.AIR, SLAB.above());
		helper.succeed();
	}
}
