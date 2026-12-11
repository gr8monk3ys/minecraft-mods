package io.github.gr8monk3ys.speakingtubes.tube;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

/** An unwaxed tube: it ages like vanilla copper, keeping its connections. */
public class WeatheringTubeBlock extends TubeBlock implements WeatheringCopper {

	public WeatheringTubeBlock(WeatherState weatherState, Properties properties) {
		super(weatherState, properties);
	}

	@Override
	public WeatherState getAge() {
		return this.weatherState();
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return WeatheringCopper.getNext(state.getBlock()).isPresent();
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		this.changeOverTime(state, level, pos, random);
	}
}
