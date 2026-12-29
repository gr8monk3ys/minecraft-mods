package io.github.gr8monk3ys.stalacpipe.stone;

import io.github.gr8monk3ys.stalacpipe.logic.Pitch;
import java.util.OptionalInt;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Tuning with a flint, and ringing by hand or by arrow (design spec rules 2 to 4). */
public final class Striking {
	/** Vanilla's own sound for hitting pointed dripstone, by its id. */
	private static final SoundEvent SHAVED = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.pointed_dripstone.hit"));

	private Striking() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(Striking::onUseBlock);
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (level instanceof ServerLevel server && !player.isSpectator()) {
				strike(server, pos, player);
			}

			return InteractionResult.PASS;
		});
	}

	/** Rings the tuned stone that {@code pos} is part of; returns whether there was one. */
	public static boolean strike(ServerLevel level, BlockPos pos, @Nullable Entity by) {
		Stones.Hanging stone = Stones.at(level, pos);
		if (stone == null) {
			return false;
		}

		OptionalInt shave = Tunings.shave(level, stone.root());
		if (shave.isEmpty()) {
			return false;
		}

		ring(level, stone, shave.getAsInt(), stone.tip(), 1.5F, by);
		return true;
	}

	/** Sounds a stone's note at {@code at}, with a coloured note over it as a note block shows one. */
	static void ring(ServerLevel level, Stones.Hanging stone, int shave, BlockPos at, float volume, @Nullable Entity by) {
		int note = Pitch.note(stone.length(), shave);
		SoundEvent voice = stone.ice() ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_XYLOPHONE.value();
		level.playSound(null, at, voice, SoundSource.RECORDS, volume, Pitch.speed(note));
		// With a count of 0 the first offset is the note particle's colour, as a note block sends it.
		level.sendParticles(ParticleTypes.NOTE, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 0, note / 24.0, 0.0, 0.0, 1.0);
		level.gameEvent(by, GameEvent.NOTE_BLOCK_PLAY, at);
	}

	/** The first use of a flint tunes the stone; each one after shaves it a semitone higher, and the third goes back. */
	static int shaved(OptionalInt before) {
		return before.isEmpty() ? 0 : (before.getAsInt() + 1) % Pitch.SHAVES;
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator() || !player.mayBuild() || hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}

		ItemStack stack = player.getItemInHand(hand);
		BlockPos pos = hit.getBlockPos();
		if (stack.is(Items.FLINT)) {
			Stones.Hanging stone = Stones.at(level, pos);
			if (stone == null) {
				return InteractionResult.PASS;
			}

			if (level instanceof ServerLevel server) {
				int shave = shaved(Tunings.shave(server, stone.root()));
				Tunings.tune(server, stone.root(), shave);
				BlockPos tip = stone.tip();
				server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(tip)),
					tip.getX() + 0.5, tip.getY() + 0.4, tip.getZ() + 0.5, 8, 0.1, 0.1, 0.1, 0.0);
				server.playSound(null, tip, SHAVED, SoundSource.BLOCKS, 0.7F, 1.4F);
				ring(server, stone, shave, tip, 1.5F, player);
			}

			return InteractionResult.SUCCESS;
		}

		if (stack.isEmpty() && level instanceof ServerLevel server && strike(server, pos, player)) {
			return InteractionResult.SUCCESS_SERVER;
		}

		return InteractionResult.PASS;
	}
}
