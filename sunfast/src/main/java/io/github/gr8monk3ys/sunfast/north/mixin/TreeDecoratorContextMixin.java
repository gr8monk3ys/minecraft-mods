package io.github.gr8monk3ys.sunfast.north.mixin;

import io.github.gr8monk3ys.sunfast.north.NorthMoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Most vines in jungles and swamps come with the trees, not from the vines feature, so they favour north here (spec rule 11). */
@Mixin(TreeDecorator.Context.class)
public abstract class TreeDecoratorContextMixin {
	@Shadow
	public abstract WorldGenLevel level();

	@Inject(method = "placeVine", at = @At("HEAD"), cancellable = true)
	private void sunfast$favourNorthFaces(BlockPos pos, BooleanProperty side, CallbackInfo ci) {
		for (Direction attachment : Direction.Plane.HORIZONTAL) {
			if (VineBlock.getPropertyForFace(attachment) == side && !NorthMoss.keepVine(this.level().getLevel(), pos, attachment)) {
				ci.cancel();
			}
		}
	}
}
