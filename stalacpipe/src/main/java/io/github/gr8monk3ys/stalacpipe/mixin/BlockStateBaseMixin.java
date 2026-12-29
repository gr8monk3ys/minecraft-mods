package io.github.gr8monk3ys.stalacpipe.mixin;

import io.github.gr8monk3ys.stalacpipe.stone.Striking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Arrows, snowballs and anything else thrown at a tuned stone ring it (design spec rule 4). */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
	@Inject(method = "onProjectileHit", at = @At("HEAD"))
	private void stalacpipe$ring(Level level, BlockState state, BlockHitResult hit, Projectile projectile, CallbackInfo ci) {
		if (state.getBlock() instanceof SpeleothemBlock && level instanceof ServerLevel server) {
			Striking.strike(server, hit.getBlockPos(), projectile);
		}
	}
}
