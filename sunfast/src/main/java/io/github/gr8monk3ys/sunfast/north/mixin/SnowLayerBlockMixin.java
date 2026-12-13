package io.github.gr8monk3ys.sunfast.north.mixin;

import io.github.gr8monk3ys.sunfast.north.SunnySnow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Snow on a sunny south-facing slope loses layers; north-facing snow keeps them (spec rule 12). */
@Mixin(SnowLayerBlock.class)
public abstract class SnowLayerBlockMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void sunfast$sunMeltsSouthFacingSnow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (SunnySnow.melt(state, level, pos, random)) {
			ci.cancel();
		}
	}
}
