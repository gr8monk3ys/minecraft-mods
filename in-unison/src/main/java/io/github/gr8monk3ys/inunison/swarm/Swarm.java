package io.github.gr8monk3ys.inunison.swarm;

import io.github.gr8monk3ys.inunison.InUnisonRules;
import io.github.gr8monk3ys.inunison.logic.Rhythm;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;

/** Flashes each bush on its beat at night, moves the beats together at dusk, and pulses the settled ones (design spec rules 1 to 5). */
public final class Swarm {
	/** Bushes this close, straight line, see each other. */
	public static final int SIGHT = 8;
	/** Bushes this close to a player are awake. */
	public static final int AWAKE = 64;
	/** How long a settled bush's redstone pulse lasts. */
	public static final int PULSE = 4;
	/** How often the list of awake bushes is made again. */
	private static final int LOOK = 40;

	private record Bush(BlockPos pos, double beat, int strength) {
	}

	private static final class State {
		List<Bush> awake = List.of();
		boolean night;
		boolean started;
		/** Bushes giving a pulse now: how strong, and when it ends. */
		final Map<BlockPos, int[]> pulsing = new HashMap<>();
	}

	private static final Map<ServerLevel, State> STATES = new WeakHashMap<>();

	private Swarm() {
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(Swarm::tick);
	}

	private static State state(ServerLevel level) {
		return STATES.computeIfAbsent(level, l -> new State());
	}

	private static void tick(ServerLevel level) {
		State state = state(level);
		endPulses(level, state);
		boolean night = !level.isBrightOutside() && level.getGameRules().get(InUnisonRules.FLASHING);
		boolean dusk = night && !state.night && state.started;
		state.night = night;
		state.started = true;
		if (!night) {
			state.awake = List.of();
			return;
		}

		if (dusk) {
			night(level, around(level));
		}

		if (dusk || level.getGameTime() % LOOK == 0) {
			state.awake = look(level, around(level));
		}

		for (Bush bush : state.awake) {
			if (Rhythm.flashesAt(bush.beat(), level.getGameTime()) && level.getBlockState(bush.pos()).is(Blocks.FIREFLY_BUSH)) {
				flash(level, state, bush);
			}
		}
	}

	private static Set<BlockPos> around(ServerLevel level) {
		Set<BlockPos> bushes = new LinkedHashSet<>();
		for (ServerPlayer player : level.players()) {
			bushes.addAll(Bushes.near(level, player.blockPosition(), AWAKE));
		}

		return bushes;
	}

	private static Map<BlockPos, Double> beats(ServerLevel level, Collection<BlockPos> bushes) {
		Map<BlockPos, Double> beats = new LinkedHashMap<>();
		bushes.forEach(pos -> beats.put(pos, Bushes.beat(level, pos)));
		return beats;
	}

	private static boolean inSight(BlockPos a, BlockPos b) {
		return !a.equals(b) && a.closerThan(b, SIGHT + 0.01);
	}

	/** Sorts bushes into banks: each bush is in sight of another in its bank, and of none outside it. */
	private static List<List<BlockPos>> banks(Collection<BlockPos> bushes) {
		Set<BlockPos> left = new LinkedHashSet<>(bushes);
		List<List<BlockPos>> banks = new ArrayList<>();
		while (!left.isEmpty()) {
			List<BlockPos> bank = new ArrayList<>(List.of(left.iterator().next()));
			left.remove(bank.getFirst());
			for (int i = 0; i < bank.size(); i++) {
				BlockPos pos = bank.get(i);
				List<BlockPos> seen = left.stream().filter(other -> inSight(pos, other)).toList();
				left.removeAll(seen);
				bank.addAll(seen);
			}

			banks.add(bank);
		}

		return banks;
	}

	/**
	 * One night together: every bush moves toward the middle of its bank, all at once. The whole bank and not only the
	 * bushes in sight, because a ring of bushes round a pond that each follow their neighbours can end up chasing each
	 * other round it for good.
	 */
	public static void night(ServerLevel level, Collection<BlockPos> bushes) {
		Map<BlockPos, Double> beats = beats(level, bushes);
		for (List<BlockPos> bank : banks(bushes)) {
			if (bank.size() > 1) {
				double middle = Rhythm.middle(bank.stream().map(beats::get).toList());
				bank.forEach(pos -> Bushes.keep(level, pos, Rhythm.afterNight(beats.get(pos), middle)));
			}
		}
	}

	/** How strong a settled bush's pulse is: one more than the bushes in sight, all in step with it, or 0 if they aren't. */
	public static int strength(ServerLevel level, BlockPos pos, Collection<BlockPos> bushes) {
		return strength(pos, beats(level, bushes));
	}

	private static int strength(BlockPos pos, Map<BlockPos, Double> beats) {
		List<Double> neighbours = beats.entrySet().stream().filter(e -> inSight(pos, e.getKey())).map(Map.Entry::getValue).toList();
		return Rhythm.settled(beats.get(pos), neighbours) ? Math.min(15, neighbours.size() + 1) : 0;
	}

	private static List<Bush> look(ServerLevel level, Set<BlockPos> bushes) {
		Map<BlockPos, Double> beats = beats(level, bushes);
		return bushes.stream().map(pos -> new Bush(pos, beats.get(pos), strength(pos, beats))).toList();
	}

	private static void flash(ServerLevel level, State state, Bush bush) {
		BlockPos pos = bush.pos();
		Glows.flash(level, pos);
		if (bush.strength() > 0) {
			state.pulsing.put(pos, new int[] {bush.strength(), PULSE});
			level.updateNeighborsAt(pos, Blocks.FIREFLY_BUSH);
		}
	}

	private static void endPulses(ServerLevel level, State state) {
		List<BlockPos> over = new ArrayList<>();
		Iterator<Map.Entry<BlockPos, int[]>> it = state.pulsing.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, int[]> pulse = it.next();
			if (--pulse.getValue()[1] <= 0) {
				it.remove();
				over.add(pulse.getKey());
			}
		}

		over.forEach(pos -> level.updateNeighborsAt(pos, Blocks.FIREFLY_BUSH));
	}

	/** The redstone signal the bush at {@code pos} gives now. */
	public static int signal(BlockGetter getter, BlockPos pos) {
		if (!(getter instanceof ServerLevel level)) {
			return 0;
		}

		int[] pulse = state(level).pulsing.get(pos);
		return pulse == null ? 0 : pulse[0];
	}
}
