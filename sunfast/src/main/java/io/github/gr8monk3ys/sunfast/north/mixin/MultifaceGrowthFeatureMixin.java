package io.github.gr8monk3ys.sunfast.north.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import io.github.gr8monk3ys.sunfast.north.TrunkMossBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.MultifaceGrowthFeature;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Generated glow lichen and trunk moss skip some faces, mostly south ones (spec rule 11). Sculk veins are left alone. */
@Mixin(MultifaceGrowthFeature.class)
public abstract class MultifaceGrowthFeatureMixin {
	@WrapOperation(
		method = "placeGrowthIfPossible",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/MultifaceSpreadeableBlock;getStateForPlacement(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/level/block/state/BlockState;"
		)
	)
	private @Nullable BlockState sunfast$favourNorthFaces(
		MultifaceSpreadeableBlock block, BlockState oldState, BlockGetter getter, BlockPos pos, Direction direction, Operation<BlockState> original,
		@Local(argsOnly = true) WorldGenLevel level, @Local(argsOnly = true) RandomSource random
	) {
		BlockState placed = original.call(block, oldState, getter, pos, direction);
		if (placed == null || !(block instanceof GlowLichenBlock || block instanceof TrunkMossBlock)) {
			return placed;
		}

		// Trunk moss is this module's own plant, so with the rule off it doesn't generate at all.
		if (block instanceof TrunkMossBlock && !NorthMoss.active(level.getLevel())) {
			return null;
		}

		return NorthMoss.keep(level.getLevel(), random, direction) ? placed : null;
	}
}
