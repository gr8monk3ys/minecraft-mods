package io.github.gr8monk3ys.speakingtubes.tube;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds no data and never ticks. It exists so each tube shows up in Fabric's block entity load and unload events,
 * which keep {@link io.github.gr8monk3ys.speakingtubes.relay.TubeIndex} in step with loaded chunks.
 */
public class TubeBlockEntity extends BlockEntity {
	public TubeBlockEntity(BlockPos pos, BlockState state) {
		super(TubeFeature.BLOCK_ENTITY, pos, state);
	}
}
