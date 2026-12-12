package io.github.gr8monk3ys.seasoned.cooking.mixin;

import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Spec rule 8: a comparator reads a campfire's best tier. Vanilla campfires have no comparator output at all. */
@Mixin(CampfireBlock.class)
abstract class CampfireBlockMixin {
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		BlockEntity entity = level.getBlockEntity(pos);
		return entity instanceof CampfireBlockEntity campfire ? SeasoningFeature.comparatorSignal(campfire) : 0;
	}
}
