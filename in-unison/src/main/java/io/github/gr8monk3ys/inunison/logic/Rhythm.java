package io.github.gr8monk3ys.inunison.logic;

import java.util.Collection;

/** When a bush flashes, and how neighbours pull each other into step (design spec rules 1 to 3). */
public final class Rhythm {
	/** Ticks from one flash of a bush to its next: four seconds. */
	public static final int PERIOD = 80;
	/** How far of the way to its bank's middle a bush moves each night. */
	public static final double PULL = 0.5;
	/** Flashes this close together look like one, in ticks. */
	public static final double IN_STEP = 2.0;

	private Rhythm() {
	}

	/** The beat a bush starts on: anywhere in the period, and always the same for the same spot. */
	public static double first(int x, int y, int z) {
		long mix = x * 73_428_767L ^ y * 9_122_971L ^ z * 43_828_639L;
		mix = (mix ^ mix >>> 31) * 0x9E3779B97F4A7C15L;
		return Long.remainderUnsigned(mix >>> 13, PERIOD * 16L) / 16.0;
	}

	public static boolean flashesAt(double beat, long time) {
		return Math.floorMod(time, PERIOD) == Math.floorMod(Math.round(beat), PERIOD);
	}

	/** How far {@code to} is ahead of {@code from}, the short way round: -40 to 40. */
	public static double ahead(double from, double to) {
		double gap = (to - from) % PERIOD;
		if (gap > PERIOD / 2.0) {
			gap -= PERIOD;
		} else if (gap < -PERIOD / 2.0) {
			gap += PERIOD;
		}

		return gap;
	}

	/** The middle of a bank's beats, going round the period like a clock face. */
	public static double middle(Collection<Double> beats) {
		double x = 0.0;
		double y = 0.0;
		for (double beat : beats) {
			x += Math.cos(beat * Math.TAU / PERIOD);
			y += Math.sin(beat * Math.TAU / PERIOD);
		}

		if (Math.hypot(x, y) < 1.0E-6) {
			// Spread evenly all round, so no beat is the middle. Any one will do, as long as it is the same for all.
			return beats.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
		}

		return (Math.atan2(y, x) * PERIOD / Math.TAU + PERIOD) % PERIOD;
	}

	/** A bush's beat after one night in a bank with this {@code middle}: half way there. */
	public static double afterNight(double own, double middle) {
		return ((own + PULL * ahead(own, middle)) % PERIOD + PERIOD) % PERIOD;
	}

	/** Whether a bush is in step with every neighbour, and has at least one. */
	public static boolean settled(double own, Collection<Double> neighbours) {
		return !neighbours.isEmpty() && neighbours.stream().allMatch(beat -> Math.abs(ahead(own, beat)) <= IN_STEP);
	}
}
