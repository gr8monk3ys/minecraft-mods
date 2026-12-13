package io.github.gr8monk3ys.earworms.song.mixin;

import io.github.gr8monk3ys.earworms.song.Listening;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every note a note block actually sounds goes past here on the server, whatever played it. */
@Mixin(NoteBlock.class)
abstract class NoteBlockMixin {
	@Inject(method = "triggerEvent", at = @At("HEAD"))
	private void earworms$hear(BlockState state, Level level, BlockPos pos, int b0, int b1, CallbackInfoReturnable<Boolean> cir) {
		if (level instanceof ServerLevel server && state.getValue(NoteBlock.INSTRUMENT).isTunable()) {
			Listening.noteHeard(server, pos, state.getValue(NoteBlock.NOTE));
		}
	}
}
