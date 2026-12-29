package io.github.gr8monk3ys.stalacpipe.mixin;

import io.github.gr8monk3ys.stalacpipe.stone.Stones;
import io.github.gr8monk3ys.stalacpipe.stone.Tunings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A tuned stone stops growing, or it would slide out of tune (design spec rule 6). */
@Mixin(SpeleothemBlock.class)
public abstract class SpeleothemBlockMixin {
	@Inject(method = "growStalactiteOrStalagmiteIfPossible", at = @At("HEAD"), cancellable = true)
	private void stalacpipe$keepInTune(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		Stones.Hanging stone = Stones.at(level, pos);
		if (stone != null && Tunings.shave(level, stone.root()).isPresent()) {
			ci.cancel();
		}
	}
}
