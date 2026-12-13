package io.github.gr8monk3ys.sunfast.fade;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Wool at one of the faded stages. Waxing sets {@link #WAXED}, which stops it fading further. */
public class FadedWoolBlock extends Block {
	public static final BooleanProperty WAXED = BooleanProperty.create("waxed");

	public FadedWoolBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WAXED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WAXED);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return Fading.canStillFade(state);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Fading.randomTick(state, level, pos, random);
	}
}
