package io.github.gr8monk3ys.sunfast.fade.mixin;

import io.github.gr8monk3ys.sunfast.fade.VanillaDyed;
import io.github.gr8monk3ys.sunfast.fade.Fading;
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

/** Makes vanilla's dyed wool and carpet tick randomly so they can fade. Every other block is left as it was. */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
	@Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
	private void sunfast$dyedWoolTicks(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (VanillaDyed.is(this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "randomTick", at = @At("HEAD"))
	private void sunfast$dyedWoolFades(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (VanillaDyed.is(this)) {
			Fading.randomTick(state, level, pos, random);
		}
	}
}
