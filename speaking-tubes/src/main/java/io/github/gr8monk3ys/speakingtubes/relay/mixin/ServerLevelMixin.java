package io.github.gr8monk3ys.speakingtubes.relay.mixin;

import io.github.gr8monk3ys.speakingtubes.relay.RelayFeature;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
	@Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V", at = @At("TAIL"))
	private void speakingtubes$relayGameEvent(Holder<GameEvent> event, Vec3 position, GameEvent.Context context, CallbackInfo ci) {
		RelayFeature.onGameEvent((ServerLevel) (Object) this, event, position, context);
	}

	@Inject(
		method = "playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
		at = @At("TAIL")
	)
	private void speakingtubes$relaySound(
		@Nullable Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed,
		CallbackInfo ci
	) {
		RelayFeature.onSound((ServerLevel) (Object) this, x, y, z, sound, source, volume, pitch, seed);
	}

	@Inject(
		method = "playSeededSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
		at = @At("TAIL")
	)
	private void speakingtubes$relayEntitySound(
		@Nullable Entity except, Entity sourceEntity, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed,
		CallbackInfo ci
	) {
		RelayFeature.onSound((ServerLevel) (Object) this, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(), sound, source, volume, pitch, seed);
	}
}
