package io.github.gr8monk3ys.speakingtubes.test;

import io.github.gr8monk3ys.speakingtubes.tube.TubeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Building blocks for the tube GameTests. Tests use waxed tubes unless they test aging, so random ticks can't change them. */
final class Tubes {
	static final int Y = 1;
	static final int Z = 2;

	private Tubes() {
	}

	static Block waxed(WeatherState state) {
		return TubeFeature.BLOCKS.waxed().pick(state);
	}

	static Block weathering(WeatherState state) {
		return TubeFeature.BLOCKS.weathering().pick(state);
	}

	/** A straight line of {@code length} tubes along x, starting at x = 1. Returns the far mouth. */
	static BlockPos line(GameTestHelper helper, Block tube, int length) {
		for (int x = 1; x <= length; x++) {
			helper.setBlock(new BlockPos(x, Y, Z), tube);
		}

		return new BlockPos(length, Y, Z);
	}

	/** A sculk sensor just past a mouth at the end of a line along x. */
	static BlockPos sensorAfter(GameTestHelper helper, BlockPos mouth) {
		BlockPos sensor = mouth.east();
		helper.setBlock(sensor, Blocks.SCULK_SENSOR);
		return sensor;
	}

	/** Fires a vibration one block before the line's first mouth at x = 1. */
	static void vibrateAtStart(GameTestHelper helper, Holder<GameEvent> event) {
		vibrate(helper, event, new BlockPos(0, Y, Z));
	}

	static void vibrate(GameTestHelper helper, Holder<GameEvent> event, BlockPos relative) {
		helper.getLevel().gameEvent(event, helper.absoluteVec(Vec3.atCenterOf(relative)), GameEvent.Context.of((net.minecraft.world.entity.Entity) null));
	}

	static boolean isActive(GameTestHelper helper, BlockPos sensor) {
		return helper.getBlockState(sensor).getValue(SculkSensorBlock.PHASE) == SculkSensorPhase.ACTIVE;
	}

	static void succeedWhenActive(GameTestHelper helper, BlockPos sensor) {
		helper.succeedWhen(() -> helper.assertTrue(isActive(helper, sensor), "the sculk sensor at " + sensor + " did not hear the tube"));
	}

	/** Waits long enough for any relayed vibration to reach the sensor, then checks it stayed quiet. */
	static void succeedIfQuiet(GameTestHelper helper, BlockPos sensor, int ticks) {
		int[] waited = {0};
		helper.onEachTick(() -> {
			helper.assertFalse(isActive(helper, sensor), "the sculk sensor at " + sensor + " heard what the tube should not carry");
			if (++waited[0] >= ticks) {
				helper.succeed();
			}
		});
	}
}
