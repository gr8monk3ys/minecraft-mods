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
}
