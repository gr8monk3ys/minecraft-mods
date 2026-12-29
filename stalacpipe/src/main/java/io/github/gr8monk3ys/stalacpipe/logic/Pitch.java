package io.github.gr8monk3ys.stalacpipe.logic;

/**
 * Which note a stone rings at (design spec rule 2). Its length picks a group of three neighbouring notes, longer for
 * lower, and shaving it picks one of the three. So every note from 0 to 23 is one length and one shave, and no two
 * stones that differ sound the same.
 */
public final class Pitch {
	/** Stones this long or longer all ring in the lowest group. */
	public static final int LONGEST = 8;
	public static final int SHAVES = 3;

	private Pitch() {
	}

	/** The note block note, 0 to 23, for a stone {@code length} blocks long, shaved {@code shave} times past its first tuning. */
	public static int note(int length, int shave) {
		return (LONGEST - Math.min(LONGEST, Math.max(1, length))) * SHAVES + Math.floorMod(shave, SHAVES);
	}

	/** The speed to play a sound at for a note, as vanilla's note block does it: 2^((note - 12) / 12). */
	public static float speed(int note) {
		return (float) Math.pow(2.0, (note - 12) / 12.0);
	}

	/** Ticks a drop takes to fall {@code blocks}, pulled down 0.04 blocks per tick each tick, as vanilla's drips are. */
	public static int fallTicks(double blocks) {
		return (int) Math.round(Math.sqrt(2.0 * Math.max(0.0, blocks) / 0.04));
	}
}
