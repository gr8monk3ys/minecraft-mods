package io.github.gr8monk3ys.woodwideweb.web.mixin;

import io.github.gr8monk3ys.woodwideweb.web.WebGrowth;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Linked saplings grow faster and share bone meal (design spec rules 4 to 6). */
@Mixin(SaplingBlock.class)
public abstract class SaplingBlockMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void woodwideweb$networkGrowth(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		// Vanilla would go on with the state from before this step: once the sapling is a tree, its own roll could grow a
		// second tree through the first or put the sapling back in place of the bottom log.
		if (WebGrowth.onRandomTick((SaplingBlock) (Object) this, state, level, pos, random)) {
			ci.cancel();
		}
	}

	@Inject(method = "performBonemeal", at = @At("TAIL"))
	private void woodwideweb$shareBoneMeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source, CallbackInfo ci) {
		WebGrowth.onBoneMeal(level, pos, random);
	}
}
