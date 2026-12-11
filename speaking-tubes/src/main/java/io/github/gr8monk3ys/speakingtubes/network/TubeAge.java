package io.github.gr8monk3ys.speakingtubes.network;

/** How far a path of tubes carries, and what, by the age of its oldest tube. */
public enum TubeAge {
	COPPER(64, Loudness.QUIET),
	EXPOSED(48, Loudness.QUIET),
	WEATHERED(32, Loudness.LOUD),
	OXIDIZED(24, Loudness.MUSIC);

	private final int range;
	private final Loudness quietest;

	TubeAge(int range, Loudness quietest) {
		this.range = range;
		this.quietest = quietest;
	}

	/** The most tubes a path of this age may hold, both mouths included. */
	public int range() {
		return this.range;
	}

	public boolean carries(Loudness loudness) {
		return loudness.ordinal() >= this.quietest.ordinal();
	}

	public TubeAge olderOf(TubeAge other) {
		return this.ordinal() >= other.ordinal() ? this : other;
	}

	/** The oldest age that still carries something this loud. */
	public static TubeAge oldestCarrying(Loudness loudness) {
		TubeAge oldest = COPPER;
		for (TubeAge age : values()) {
			if (age.carries(loudness)) {
				oldest = age;
			}
		}

		return oldest;
	}
}
