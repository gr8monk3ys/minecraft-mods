package io.github.gr8monk3ys.speakingtubes.relay;

import io.github.gr8monk3ys.speakingtubes.network.TubeAge;
import io.github.gr8monk3ys.speakingtubes.network.TubeView;
import io.github.gr8monk3ys.speakingtubes.tube.TubeBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** The tubes in a level, as the search sees them. A tube in an unloaded chunk counts as no tube. */
public record LevelTubeView(ServerLevel level) implements TubeView<BlockPos> {
	private BlockState stateIfLoaded(BlockPos pos) {
		return this.level.isLoaded(pos) ? this.level.getBlockState(pos) : null;
	}

	@Override
	public TubeAge age(BlockPos pos) {
		BlockState state = this.stateIfLoaded(pos);
		return state != null && state.getBlock() instanceof TubeBlock tube ? tube.age() : null;
	}

	@Override
	public Iterable<BlockPos> connections(BlockPos pos) {
		BlockState state = this.stateIfLoaded(pos);
		if (state == null || !(state.getBlock() instanceof TubeBlock)) {
			return List.of();
		}

		List<BlockPos> connections = new ArrayList<>(2);
		for (Direction direction : Direction.values()) {
			if (TubeBlock.isConnected(state, direction)) {
				connections.add(pos.relative(direction));
			}
		}

		return connections;
	}

	@Override
	public boolean isMouth(BlockPos pos) {
		BlockState state = this.stateIfLoaded(pos);
		return state != null && state.getBlock() instanceof TubeBlock && TubeBlock.isMouth(state);
	}
}
