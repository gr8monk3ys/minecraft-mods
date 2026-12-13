package io.github.gr8monk3ys.sunfast.north;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A thin moss that grows on the sides of logs, like glow lichen on stone (design spec rule 10). Only side faces: it
 * never sits on top of or under a block. Bone meal spreads it, as it does lichen.
 */
public class TrunkMossBlock extends MultifaceSpreadeableBlock implements BonemealableBlock {
	private final MultifaceSpreader spreader = new MultifaceSpreader(this);

	public TrunkMossBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected boolean isFaceSupported(Direction faceDirection) {
		return faceDirection.getAxis().isHorizontal();
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return Direction.stream().anyMatch(face -> this.spreader.canSpreadInAnyDirection(state, level, pos, face.getOpposite()));
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		this.spreader.spreadFromRandomFaceTowardRandomDirection(state, level, pos, random);
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return state.getFluidState().isEmpty();
	}

	@Override
	public MultifaceSpreader getSpreader() {
		return this.spreader;
	}
}
