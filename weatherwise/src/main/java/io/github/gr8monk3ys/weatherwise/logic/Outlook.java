package io.github.gr8monk3ys.weatherwise.logic;

/** What the sky can tell (design spec rules 1 to 3). Coarse on purpose: a sign, not a clock. */
public enum Outlook {
	/** No rain through the whole of the next day: a red sunset. */
	FAIR,
	/** Neither, or nobody can tell: the sky says nothing. */
	UNSURE,
	/** Rain within half a day and a bit: a ring round the moon at night, a red dawn in the morning. */
	RAIN_COMING;

	/** From one sunset to the end of the next day. */
	public static final int A_DAY_AND_MORE = 26_000;
	/** From dusk to the next noon or so. */
	public static final int SOON = 14_000;
	/** Two minutes ahead, when the animals notice. */
	public static final int AT_THE_DOOR = 2400;
	/** The weather won't change by itself, or how long it has left isn't settled yet. */
	public static final int UNKNOWN = -1;

	/** The outlook with {@code ticks} to go until it rains: 0 while it is raining, {@link #UNKNOWN} if that isn't settled. */
	public static Outlook at(int ticks) {
		if (ticks <= 0) {
			return UNSURE;
		}

		return ticks <= SOON ? RAIN_COMING : ticks >= A_DAY_AND_MORE ? FAIR : UNSURE;
	}

	/**
	 * Ticks until rain, from the world's own weather counters. After a {@code /weather clear} the clear time runs out
	 * first and vanilla lets the rain in on the next tick.
	 */
	public static int ticksToRain(boolean advances, boolean raining, int clearTime, int rainTime) {
		if (raining) {
			return 0;
		}

		if (!advances) {
			return UNKNOWN;
		}

		if (clearTime > 0) {
			return clearTime + 1;
		}

		return rainTime > 0 ? rainTime : UNKNOWN;
	}

	/** Whether the animals feel rain about to start. */
	public static boolean atTheDoor(int ticks) {
		return ticks > 0 && ticks <= AT_THE_DOOR;
	}
}
