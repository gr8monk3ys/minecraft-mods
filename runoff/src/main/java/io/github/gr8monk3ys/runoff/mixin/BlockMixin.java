package io.github.gr8monk3ys.runoff.mixin;

import io.github.gr8monk3ys.runoff.streak.Streaks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla tells the top block of a random column, now and then while it rains, that rain fell on it: it is how cauldrons
 * fill. Every other block ignores it, so this is where the water starts down the wall (design spec rule 1).
 */
@Mixin(Block.class)
public abstract class BlockMixin {
	@Inject(method = "handlePrecipitation", at = @At("HEAD"))
	private void runoff$rainRunsDown(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation, CallbackInfo ci) {
		if (precipitation == Biome.Precipitation.RAIN && level instanceof ServerLevel server) {
			Streaks.rain(server, pos, server.getRandom());
		}
	}
}
