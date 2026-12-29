package io.github.gr8monk3ys.freshpour.mixin;

import io.github.gr8monk3ys.freshpour.pour.Prints;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Concrete is a plain block, so walking on it runs vanilla's empty step method; this adds the print. */
@Mixin(Block.class)
public abstract class BlockMixin {
	@Inject(method = "stepOn", at = @At("HEAD"))
	private void freshpour$leavePrints(Level level, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
		if (level instanceof ServerLevel server) {
			Prints.step(server, pos, entity);
		}
	}
}
