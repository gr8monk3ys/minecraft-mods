package io.github.gr8monk3ys.freshpour.mixin;

import io.github.gr8monk3ys.freshpour.pour.WetConcrete;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The three ways powder turns into concrete: placed by water, reached by water, or dropped into it (design spec rule 1). */
@Mixin(ConcretePowderBlock.class)
public abstract class ConcretePowderBlockMixin {
	@Unique
	private void freshpour$poured(Object level, BlockPos pos, @Nullable BlockState result) {
		if (level instanceof ServerLevel server && result != null && !result.isAir() && result.getBlock() != (Object) this) {
			WetConcrete.pour(server, pos, result.getBlock());
		}
	}

	@Inject(method = "getStateForPlacement", at = @At("RETURN"))
	private void freshpour$placed(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
		this.freshpour$poured(context.getLevel(), context.getClickedPos(), cir.getReturnValue());
	}

	@Inject(method = "updateShape", at = @At("RETURN"))
	private void freshpour$reached(
		BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbourState, RandomSource random, CallbackInfoReturnable<BlockState> cir
	) {
		this.freshpour$poured(level, pos, cir.getReturnValue());
	}

	@Inject(method = "onLand", at = @At("RETURN"))
	private void freshpour$landed(Level level, BlockPos pos, BlockState state, BlockState replaced, FallingBlockEntity entity, CallbackInfo ci) {
		this.freshpour$poured(level, pos, level.getBlockState(pos));
	}
}
