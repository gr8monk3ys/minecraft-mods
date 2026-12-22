package io.github.gr8monk3ys.sunfast.north;

/**
 * How strongly moss, lichen and vines favour each side of a block. A candidate face is kept with probability
 * {@code weight / NORTH}, so north faces are always kept and south ones a third of the time (design spec rule 11).
 */
public final class FacingWeights {
	public static final double NORTH = 3.0;
	public static final double EAST_WEST = 1.5;
	public static final double SOUTH = 1.0;
	/** Up and down faces, such as vines on a ceiling: left as vanilla has them. */
	public static final double VERTICAL = NORTH;

	private FacingWeights() {
	}

	/**
	 * The chance a growth on a block face pointing this way is kept, 0 to 1. "north" is the north face of a trunk or
	 * wall, which the growth covers from the north. Directions are named as Minecraft's are.
	 */
	public static double keepChance(String direction) {
		return switch (direction) {
			case "north" -> NORTH / NORTH;
			case "south" -> SOUTH / NORTH;
			case "east", "west" -> EAST_WEST / NORTH;
			default -> VERTICAL / NORTH;
		};
	}

	/** The same for trunk moss, which is there to point north, so it is stricter: about 9 to 2 to 1. */
	public static double mossKeepChance(String direction) {
		double chance = keepChance(direction);
		return chance * chance;
	}

	/**
	 * A number from 0 to 1 that belongs to one side of one block in one world. World generation tries the same spot
	 * many times, so a new roll for each try would let nearly every south face through in the end.
	 */
	public static double faceRoll(long seed, int x, int y, int z, int side) {
		long bits = seed;
		for (int part : new int[] {x, y, z, side}) {
			bits = mix(bits + part + 0x9E3779B97F4A7C15L);
		}

		return (bits >>> 11) * 0x1.0p-53;
	}

	/** SplitMix64's finisher: neighbouring inputs give unrelated outputs. */
	private static long mix(long bits) {
		bits = (bits ^ (bits >>> 30)) * 0xBF58476D1CE4E5B9L;
		bits = (bits ^ (bits >>> 27)) * 0x94D049BB133111EBL;
		return bits ^ (bits >>> 31);
	}
}
