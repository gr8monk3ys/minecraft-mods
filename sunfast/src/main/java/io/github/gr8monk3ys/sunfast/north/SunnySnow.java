package io.github.gr8monk3ys.sunfast.north;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Design spec rule 12: on a clear day, snow facing south loses layers to the sun. */
public final class SunnySnow {
	/** About one layer a sunny day, at roughly 9 random ticks of daylight (*tune*). */
	public static final float CHANCE = 0.1F;

	private SunnySnow() {
	}

	/** Whether this snow faces south: a solid block to its north, and open sky to its south. */
	public static boolean facesSouth(ServerLevel level, BlockPos pos) {
		BlockPos north = pos.north();
		BlockPos south = pos.south();
		return level.getBlockState(north).isFaceSturdy(level, north, Direction.SOUTH)
			&& !level.getBlockState(south).isFaceSturdy(level, south, Direction.NORTH)
			&& level.canSeeSky(south);
	}

	/** Takes a layer off if the sun reaches it now; returns whether it did. */
	public static boolean melt(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!NorthMoss.active(level) || !level.isBrightOutside() || level.isRaining() || !level.canSeeSky(pos.above())) {
			return false;
		}

		if (!level.getBiome(pos).value().coldEnoughToSnow(pos, level.getSeaLevel()) || !facesSouth(level, pos) || random.nextFloat() >= CHANCE) {
			return false;
		}

		int layers = state.getValue(SnowLayerBlock.LAYERS);
		if (layers > 1) {
			level.setBlockAndUpdate(pos, state.setValue(SnowLayerBlock.LAYERS, layers - 1));
		} else {
			level.removeBlock(pos, false);
		}

		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
		return true;
	}
}
