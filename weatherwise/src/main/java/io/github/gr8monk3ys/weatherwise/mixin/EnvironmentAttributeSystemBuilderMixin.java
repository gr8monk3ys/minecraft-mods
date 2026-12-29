package io.github.gr8monk3ys.weatherwise.mixin;

import io.github.gr8monk3ys.weatherwise.sign.Signs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Bees go home, and stay home, for rain that is about to start as they do for rain that has (design spec rule 4). Vanilla
 * asks the world's environment attributes whether bees should be in, so this adds one more layer to that answer.
 */
@Mixin(EnvironmentAttributeSystem.Builder.class)
public abstract class EnvironmentAttributeSystemBuilderMixin {
	@Inject(method = "addDefaultLayers", at = @At("RETURN"))
	private void weatherwise$feelRainComing(Level level, CallbackInfoReturnable<EnvironmentAttributeSystem.Builder> cir) {
		if (level instanceof ServerLevel server) {
			cir.getReturnValue().addTimeBasedLayer(EnvironmentAttributes.BEES_STAY_IN_HIVE,
				(stay, tick) -> stay || Signs.rainAtTheDoor(server));
		}
	}
}
