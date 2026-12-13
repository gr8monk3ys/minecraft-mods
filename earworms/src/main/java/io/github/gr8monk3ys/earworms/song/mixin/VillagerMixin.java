package io.github.gr8monk3ys.earworms.song.mixin;

import io.github.gr8monk3ys.earworms.song.Ears;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the tune discount after reputation and Hero of the Village, before the prices go to the trading player. */
@Mixin(Villager.class)
abstract class VillagerMixin {
	@Inject(method = "updateSpecialPrices", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/npc/villager/Villager;getTradingPlayer()Lnet/minecraft/world/entity/player/Player;"))
	private void earworms$discount(Player player, CallbackInfo ci) {
		Ears.applyDiscount((Villager) (Object) this, player);
	}
}
