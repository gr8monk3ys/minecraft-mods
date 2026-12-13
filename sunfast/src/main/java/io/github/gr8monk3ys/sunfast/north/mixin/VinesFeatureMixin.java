package io.github.gr8monk3ys.sunfast.north.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.VinesFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Generated vines skip some side faces, mostly south ones, so they hang on north faces more often (spec rule 11). */
@Mixin(VinesFeature.class)
public abstract class VinesFeatureMixin {
	@WrapOperation(
		method = "place",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/VineBlock;isAcceptableNeighbour(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z")
	)
	private boolean sunfast$favourNorthFaces(
		BlockGetter level, BlockPos neighbourPos, Direction direction, Operation<Boolean> original,
		@Local(argsOnly = true) WorldGenLevel worldGenLevel, @Local(argsOnly = true) RandomSource random
	) {
		return original.call(level, neighbourPos, direction) && NorthMoss.keep(worldGenLevel.getLevel(), random, direction);
	}
}
