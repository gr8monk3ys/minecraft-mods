package io.github.gr8monk3ys.sunfast.fade;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Carpet at one of the faded stages. It is still wool carpet of its colour, so llamas can wear it. */
public class FadedCarpetBlock extends WoolCarpetBlock {
	public FadedCarpetBlock(DyeColor colour, BlockBehaviour.Properties properties) {
		super(colour, properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FadedWoolBlock.WAXED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FadedWoolBlock.WAXED);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return Fading.canStillFade(state);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Fading.randomTick(state, level, pos, random);
	}

	/** Waxed full-colour carpet: vanilla's look, but it never fades. */
	public static class Waxed extends WoolCarpetBlock {
		public Waxed(DyeColor colour, BlockBehaviour.Properties properties) {
			super(colour, properties);
		}
	}
}
