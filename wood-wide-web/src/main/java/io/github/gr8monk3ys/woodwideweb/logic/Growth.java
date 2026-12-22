package io.github.gr8monk3ys.woodwideweb.logic;

/** The growth numbers (design spec rules 4 to 6). */
public final class Growth {
	/** Vanilla's chance that a sapling in enough light grows a step on a random tick. */
	public static final double VANILLA = 1.0 / 7.0;
	/** The extra chance a linked sapling gets, on top of vanilla's (*tune*). */
	public static final double LINKED_EXTRA = 1.0 / 7.0;
	/** The chance each other sapling in a network grows when bone meal grows one of them (*tune*). */
	public static final double SHARED_BONE_MEAL = 0.25;

	private Growth() {
	}

	/** The extra chance per random tick: none unlinked, LINKED_EXTRA linked, raised by the bonus for a mother tree. */
	public static double extraChance(boolean linked, boolean mother, int motherBonusPercent) {
		if (!linked) {
			return 0.0;
		}

		double extra = mother ? LINKED_EXTRA * (1.0 + motherBonusPercent / 100.0) : LINKED_EXTRA;
		return Math.min(1.0 - VANILLA, extra);
	}

	/**
	 * The chance to roll before vanilla's so the two add up to {@code VANILLA + extra}: vanilla only rolls when this
	 * roll misses, so one tick never grows a sapling twice.
	 */
	public static double firstRoll(double extra) {
		return extra / (1.0 - VANILLA);
	}
}
