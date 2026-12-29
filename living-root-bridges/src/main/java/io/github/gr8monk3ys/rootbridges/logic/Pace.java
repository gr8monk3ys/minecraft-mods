package io.github.gr8monk3ys.rootbridges.logic;

/** How often a random tick does something, at growth speed 100 (design spec rules 2, 4 and 6; all *tune*). */
public final class Pace {
	/** One bamboo block taken over: about 3.5 minutes, once the root beside it has knitted. */
	public static final double CREEP = 0.33;
	/** Thin to knitted: about 8 minutes. */
	public static final double KNIT = 0.14;
	/** Knitted to thick: about 11 minutes. */
	public static final double THICKEN = 0.10;
	/** One missing block mended: about 5 minutes. */
	public static final double MEND = 0.25;

	private Pace() {
	}

	public static double chance(double base, int speedPercent) {
		return Math.min(1.0, base * Math.max(0, speedPercent) / 100.0);
	}
}
