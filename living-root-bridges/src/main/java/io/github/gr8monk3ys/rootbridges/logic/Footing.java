package io.github.gr8monk3ys.rootbridges.logic;

/** Who thin roots hold (design spec rule 5): cats, wolves, foxes, chickens, rabbits and dropped items, but no people. */
public final class Footing {
	/** The biggest body, in cubic blocks, that thin roots hold. A wolf is 0.31, a player 0.65 and a pig 0.73. */
	public static final double MOST = 0.4;

	private Footing() {
	}

	public static boolean thinRootsHold(double width, double height) {
		return width * width * height <= MOST;
	}
}
