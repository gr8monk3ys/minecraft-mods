package io.github.gr8monk3ys.stalacpipe.logic;

/**
 * When a stone lets a drop go (design spec rule 5): once in every interval, at a moment that differs from stone to stone
 * and from drop to drop. So a cave never repeats itself, and never falls silent for minutes as pure chance would let it.
 */
public final class Beat {
	private Beat() {
	}

	public static boolean dripsAt(long stone, long time, int interval) {
		long round = Math.floorDiv(time, (long) interval);
		return Math.floorMod(time, (long) interval) == moment(stone, round, interval);
	}

	private static long moment(long stone, long round, int interval) {
		long mix = stone * 0x9E3779B97F4A7C15L + round * 0xC2B2AE3D27D4EB4FL;
		mix = (mix ^ mix >>> 30) * 0xBF58476D1CE4E5B9L;
		mix = (mix ^ mix >>> 27) * 0x94D049BB133111EBL;
		return Math.floorMod(mix ^ mix >>> 31, (long) interval);
	}
}
