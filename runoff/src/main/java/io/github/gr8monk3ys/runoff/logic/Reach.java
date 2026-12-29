package io.github.gr8monk3ys.runoff.logic;

/** How far down a wall a streak runs (design spec rule 3): 2 to 5 blocks, always the same for the same spot. */
public final class Reach {
	public static final int SHORTEST = 2;
	public static final int LONGEST = 5;

	private Reach() {
	}

	/** {@code side} tells the four walls of one block apart, so a corner doesn't streak evenly. */
	public static int at(int x, int y, int z, int side) {
		long mix = x * 73_428_767L ^ y * 9_122_971L ^ z * 43_828_639L ^ side * 19_349_663L;
		mix = (mix ^ mix >>> 31) * 0x9E3779B97F4A7C15L;
		return SHORTEST + (int) Long.remainderUnsigned(mix >>> 17, LONGEST - SHORTEST + 1);
	}
}
