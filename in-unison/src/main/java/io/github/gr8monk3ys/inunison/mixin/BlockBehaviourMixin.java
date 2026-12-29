package io.github.gr8monk3ys.inunison.mixin;

import io.github.gr8monk3ys.inunison.swarm.FireflyBushes;
import io.github.gr8monk3ys.inunison.swarm.Swarm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets vanilla's firefly bush give a redstone signal (design spec rule 4). Every other block is left as it was. */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
	@Inject(method = "isSignalSource", at = @At("HEAD"), cancellable = true)
	private void inunison$bushesSignal(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (FireflyBushes.is(this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getSignal", at = @At("HEAD"), cancellable = true)
	private void inunison$pulse(BlockState state, BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
		if (FireflyBushes.is(this)) {
			cir.setReturnValue(Swarm.signal(level, pos));
		}
	}
}
