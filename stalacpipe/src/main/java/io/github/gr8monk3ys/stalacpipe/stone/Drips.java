package io.github.gr8monk3ys.stalacpipe.stone;

import io.github.gr8monk3ys.stalacpipe.StalacpipeRules;
import io.github.gr8monk3ys.stalacpipe.logic.Beat;
import io.github.gr8monk3ys.stalacpipe.logic.Pitch;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

/** Tuned stones with water above them drip, and a drop that lands on a stalagmite rings (design spec rule 5). */
public final class Drips {
	/** Vanilla dripstone stops dripping at 11 blocks long. */
	public static final int LONGEST_DRIPPING = 10;
	/** How far below its tip a stone's drop can still be heard to land. */
	public static final int DEEPEST = 16;
	/** Drops nobody could hear are skipped. */
	private static final double HEARD = 32.0;

	/** A drop on its way down. Not saved: a restart loses at most the drops in the air. */
	private record Drop(long lands, Stones.Hanging stone, int shave, BlockPos on) {
	}

	private static final Map<ServerLevel, List<Drop>> FALLING = new WeakHashMap<>();

	private Drips() {
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(Drips::tick);
	}

	private static void tick(ServerLevel level) {
		land(level);
		if (Tunings.loaded(level).isEmpty()) {
			return;
		}

		int interval = level.getGameRules().get(StalacpipeRules.DRIP_INTERVAL);
		boolean drips = level.getGameRules().get(StalacpipeRules.DRIPS);
		for (LevelChunk chunk : List.copyOf(Tunings.loaded(level))) {
			for (Tunings.Tuned tuned : Tunings.in(chunk)) {
				if (!Beat.dripsAt(tuned.root().asLong(), level.getGameTime(), interval)) {
					continue;
				}

				BlockPos root = tuned.root();
				Stones.Hanging stone = Stones.at(level, root);
				if (stone == null || !stone.root().equals(root)) {
					Tunings.forget(level, root);
				} else if (drips && level.hasNearbyAlivePlayer(root.getX() + 0.5, root.getY() + 0.5, root.getZ() + 0.5, HEARD)) {
					release(level, stone, tuned.shave());
				}
			}
		}
	}

	/** Whether water stands over the block the stone hangs from, as vanilla needs for a drip. Ice never drips. */
	public static boolean isFed(ServerLevel level, Stones.Hanging stone) {
		return !stone.ice() && stone.length() <= LONGEST_DRIPPING && level.getFluidState(stone.root().above(2)).is(FluidTags.WATER);
	}

	/** The stalagmite tip under a stone, if a drop would land on one. */
	public static @Nullable BlockPos below(ServerLevel level, Stones.Hanging stone) {
		for (int down = 1; down <= DEEPEST; down++) {
			BlockPos pos = stone.tip().below(down);
			BlockState state = level.getBlockState(pos);
			if (Stones.isStanding(state)) {
				return pos;
			}

			if (!state.isAir()) {
				return null;
			}
		}

		return null;
	}

	/** Lets one drop go; returns whether it will ring. */
	public static boolean release(ServerLevel level, Stones.Hanging stone, int shave) {
		BlockPos on = isFed(level, stone) ? below(level, stone) : null;
		if (on == null) {
			return false;
		}

		BlockPos tip = stone.tip();
		level.sendParticles(ParticleTypes.FALLING_DRIPSTONE_WATER, tip.getX() + 0.5, tip.getY() + 0.3, tip.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
		long lands = level.getGameTime() + Pitch.fallTicks(tip.getY() - on.getY());
		FALLING.computeIfAbsent(level, l -> new ArrayList<>()).add(new Drop(lands, stone, shave, on));
		return true;
	}

	private static void land(ServerLevel level) {
		List<Drop> falling = FALLING.get(level);
		if (falling == null || falling.isEmpty()) {
			return;
		}

		Iterator<Drop> it = falling.iterator();
		while (it.hasNext()) {
			Drop drop = it.next();
			if (level.getGameTime() < drop.lands()) {
				continue;
			}

			it.remove();
			if (Stones.isStanding(level.getBlockState(drop.on()))) {
				level.playSound(null, drop.on(), SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.BLOCKS, 0.6F, 1.0F);
				Striking.ring(level, drop.stone(), drop.shave(), drop.on(), 0.8F, null);
			}
		}
	}
}
