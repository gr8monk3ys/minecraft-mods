package io.github.gr8monk3ys.inunison.test;

import com.mojang.authlib.GameProfile;
import io.github.gr8monk3ys.inunison.logic.Rhythm;
import io.github.gr8monk3ys.inunison.swarm.Bushes;
import io.github.gr8monk3ys.inunison.swarm.Swarm;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 6, on a bank of grass 16 by 12. */
public class SwarmGameTests {
	private static final String BANK = "inunison-test:bank";
	private static final int NIGHT = 18_000;

	private static List<BlockPos> plant(GameTestHelper helper, BlockPos... spots) {
		List<BlockPos> bushes = new ArrayList<>();
		for (BlockPos spot : spots) {
			helper.setBlock(spot, Blocks.FIREFLY_BUSH);
			bushes.add(helper.absolutePos(spot));
		}

		return bushes;
	}

	private static BlockPos at(int x, int z) {
		return new BlockPos(x, 1, z);
	}

	private static ServerPlayer visitor(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "visitor"), false);
		ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
		player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(at(1, 1))));
		return player;
	}

	private static int nightsToSettle(ServerLevel level, List<BlockPos> bushes) {
		for (int night = 0; night < 40; night++) {
			if (bushes.stream().allMatch(pos -> Swarm.strength(level, pos, bushes) > 0)) {
				return night;
			}

			Swarm.night(level, bushes);
		}

		return 40;
	}

	@GameTest(structure = BANK)
	public void bushesAreFoundAndForgotten(GameTestHelper helper) {
		List<BlockPos> planted = plant(helper, at(4, 4), at(7, 6));
		BlockPos middle = helper.absolutePos(at(5, 5));
		List<BlockPos> found = Bushes.near(helper.getLevel(), middle, 5);
		helper.assertTrue(found.containsAll(planted) && found.size() == 2, "found " + found + " of " + planted);
		helper.setBlock(at(4, 4), Blocks.AIR);
		helper.assertValueEqual(Bushes.near(helper.getLevel(), middle, 5), List.of(planted.get(1)), "bushes after one was cut");
		helper.succeed();
	}

	@GameTest(structure = BANK)
	public void aBankFallsIntoStepOverAFewNightsAndRemembers(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<BlockPos> bushes = plant(helper, at(3, 3), at(6, 4), at(5, 7), at(8, 6));
		int nights = nightsToSettle(level, bushes);
		helper.assertTrue(nights >= 2 && nights <= 8, "not settled after " + nights + " nights");
		for (BlockPos pos : bushes) {
			helper.assertValueEqual(Swarm.strength(level, pos, bushes), 4, "strength among four");
			helper.assertTrue(Math.abs(Rhythm.ahead(Bushes.beat(level, bushes.getFirst()), Bushes.beat(level, pos))) <= Rhythm.IN_STEP, "out of step");
		}

		helper.succeed();
	}

	/** Bushes round a pond, each in sight of only the next ones along: the whole ring still settles as fast as a clump. */
	@GameTest(structure = BANK)
	public void aRingSettlesToo(GameTestHelper helper) {
		List<BlockPos> ring = plant(helper, at(1, 1), at(8, 0), at(15, 1), at(15, 6), at(15, 11), at(8, 11), at(1, 11), at(1, 6));
		int nights = nightsToSettle(helper.getLevel(), ring);
		helper.assertTrue(nights <= 8, "a ring took " + nights + " nights");
		helper.succeed();
	}

	@GameTest(structure = BANK)
	public void aBushAloneOrOutOfSightKeepsItsOwnTime(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<BlockPos> bushes = plant(helper, at(1, 6), at(14, 6));
		double before = Bushes.beat(level, bushes.getFirst());
		Swarm.night(level, bushes);
		helper.assertValueEqual(Bushes.beat(level, bushes.getFirst()), before, "beat of a bush 13 blocks from the next");
		helper.assertValueEqual(Swarm.strength(level, bushes.getFirst(), bushes), 0, "strength alone");
		helper.succeed();
	}

	/** The whole thing running by itself: settled bushes at night light a wire beside them, all at once, every four seconds. */
	@GameTest(structure = BANK, environment = "inunison-test:night", maxTicks = 600)
	public void settledBushesPulseTogetherAtNight(GameTestHelper helper) {
		helper.setTime(NIGHT);
		ServerLevel level = helper.getLevel();
		List<BlockPos> bushes = plant(helper, at(4, 4), at(8, 4), at(6, 7));
		helper.setBlock(at(4, 3), Blocks.REDSTONE_WIRE);
		helper.setBlock(at(8, 3), Blocks.REDSTONE_WIRE);
		nightsToSettle(level, bushes);
		ServerPlayer player = visitor(helper);
		List<Long> first = new ArrayList<>();
		List<Long> second = new ArrayList<>();
		int[] was = {0, 0};
		helper.onEachTick(() -> {
			int a = helper.getBlockState(at(4, 3)).getValue(BlockStateProperties.POWER);
			int b = helper.getBlockState(at(8, 3)).getValue(BlockStateProperties.POWER);
			if (a > 0 && was[0] == 0) {
				first.add(helper.getTick());
				helper.assertValueEqual(a, 3, "power from three bushes in step");
			}

			if (b > 0 && was[1] == 0) {
				second.add(helper.getTick());
			}

			was[0] = a;
			was[1] = b;
		});
		helper.runAfterDelay(400, () -> {
			level.getServer().getPlayerList().remove(player);
			helper.assertTrue(first.size() >= 4, "pulses in twenty seconds: " + first);
			helper.assertValueEqual(first.get(2) - first.get(1), (long) Rhythm.PERIOD, "ticks between pulses");
			helper.assertTrue(Math.abs(first.get(1) - second.get(1)) <= 2, "pulses at " + first + " and " + second);
			helper.succeed();
		});
	}

	private static void assertDark(GameTestHelper helper, int time) {
		helper.setTime(time);
		ServerLevel level = helper.getLevel();
		List<BlockPos> bushes = plant(helper, at(4, 4), at(6, 4));
		nightsToSettle(level, bushes);
		ServerPlayer player = visitor(helper);
		helper.onEachTick(() -> bushes.forEach(pos -> helper.assertValueEqual(Swarm.signal(level, pos), 0, "signal")));
		helper.runAfterDelay(200, () -> {
			level.getServer().getPlayerList().remove(player);
			helper.succeed();
		});
	}

	@GameTest(structure = BANK, environment = "inunison-test:day", maxTicks = 300)
	public void nothingFlashesByDay(GameTestHelper helper) {
		assertDark(helper, 6000);
	}

	@GameTest(structure = BANK, environment = "inunison-test:off", maxTicks = 300)
	public void theGameRuleTurnsItOff(GameTestHelper helper) {
		assertDark(helper, NIGHT);
	}
}
