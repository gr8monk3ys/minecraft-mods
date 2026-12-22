package io.github.gr8monk3ys.sunfast.north.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import io.github.gr8monk3ys.sunfast.north.TrunkMossBlock;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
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
		@Local(argsOnly = true) WorldGenLevel level
	) {
		BlockState placed = original.call(block, oldState, getter, pos, direction);
		if (placed == null || !(block instanceof GlowLichenBlock || block instanceof TrunkMossBlock)) {
			return placed;
		}

		// Trunk moss is this module's own plant, so with the rule off it doesn't generate at all.
		if (block instanceof TrunkMossBlock && !NorthMoss.active(level.getLevel())) {
			return null;
		}

		return NorthMoss.keepFace(level.getLevel(), pos, direction, block instanceof TrunkMossBlock) ? placed : null;
	}

	/** A growth that spreads as it generates may only go to a face that would have been kept, and moss only onto logs. */
	@WrapOperation(
		method = "placeGrowthIfPossible",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/MultifaceSpreader;spreadFromFaceTowardRandomDirection(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Z)Ljava/util/Optional;"
		)
	)
	private Optional<MultifaceSpreader.SpreadPos> sunfast$spreadToKeptFaces(
		MultifaceSpreader spreader, BlockState state, LevelAccessor accessor, BlockPos pos, Direction face, RandomSource random, boolean postProcess,
		Operation<Optional<MultifaceSpreader.SpreadPos>> original, @Local(argsOnly = true) WorldGenLevel level
	) {
		if (!(state.getBlock() instanceof MultifaceSpreadeableBlock block) || !(block instanceof GlowLichenBlock || block instanceof TrunkMossBlock)
			|| !NorthMoss.active(level.getLevel())) {
			return original.call(spreader, state, accessor, pos, face, random, postProcess);
		}

		boolean moss = block instanceof TrunkMossBlock;
		MultifaceSpreader.SpreadConfig vanilla = new MultifaceSpreader.DefaultSpreaderConfig(block);
		return Direction.allShuffled(random).stream()
			.map(toward -> spreader.getSpreadFromFaceTowardDirection(state, accessor, pos, face, toward, (getter, source, target) ->
				vanilla.canSpreadInto(getter, source, target)
					&& (!moss || getter.getBlockState(target.pos().relative(target.face())).is(BlockTags.OVERWORLD_NATURAL_LOGS))
					&& NorthMoss.keepFace(level.getLevel(), target.pos(), target.face(), moss)))
			.flatMap(Optional::stream)
			.findFirst()
			.flatMap(target -> spreader.spreadToFace(accessor, target, postProcess));
	}
}
