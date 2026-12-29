package io.github.gr8monk3ys.hitchhikers.logic;

/** The numbers behind picking up and dropping seeds (design spec rules 1 to 4; all *tune*). */
public final class Odds {
	/** Seeds a full fleece holds, and any other coat, and a shorn sheep. */
	public static final int FLEECE = 4;
	public static final int COAT = 2;
	public static final int SHORN = 1;
	/** The chance each second of walking through a plant that one seed sticks: about six seconds. */
	public static final double STICK = 0.16;
	/** The chance each second of walking that one seed falls: about forty seconds, some 30 to 60 blocks on. */
	public static final double FALL = 0.025;
	/** How far an animal must have gone in the last second to count as walking, in blocks. */
	public static final double WALKING = 0.3;
	/** A fallen seed comes up 5 to 10 minutes later. */
	public static final int SPROUT_LEAST = 6000;
	public static final int SPROUT_SPREAD = 6000;

	private Odds() {
	}

	/** How many seeds an animal can carry. */
	public static int room(boolean fleece, boolean shorn, boolean coat) {
		if (fleece) {
			return shorn ? SHORN : FLEECE;
		}

		return coat ? COAT : 0;
	}
}
