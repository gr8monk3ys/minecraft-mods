package io.github.gr8monk3ys.rootbridges.mixin;

import io.github.gr8monk3ys.rootbridges.bridge.Bridges;
import io.github.gr8monk3ys.rootbridges.bridge.GuideBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes vanilla's bamboo block tick randomly, so roots can creep over it. Every other block is left as it was. */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
	@Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
	private void rootbridges$bambooTicks(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (GuideBlock.is(this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "randomTick", at = @At("HEAD"))
	private void rootbridges$rootsCreep(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (GuideBlock.is(this)) {
			Bridges.tickGuide(state, level, pos, random);
		}
	}
}
