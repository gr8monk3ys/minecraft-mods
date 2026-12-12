package io.github.gr8monk3ys.seasoned.cooking;

/** What a group's score is worth. Thresholds and bonuses are in the design spec, rule 3. */
public enum SeasoningTier {
	NONE(0, 1.0F, 1.0F),
	LIGHTLY(16, 0.9F, 1.1F),
	WELL(64, 0.8F, 1.2F),
	MASTER(128, 0.7F, 1.3F);

	private final int threshold;
	private final float cookTimeFactor;
	private final float saturationFactor;

	SeasoningTier(int threshold, float cookTimeFactor, float saturationFactor) {
		this.threshold = threshold;
		this.cookTimeFactor = cookTimeFactor;
		this.saturationFactor = saturationFactor;
	}

	public int threshold() {
		return this.threshold;
	}

	public float saturationFactor() {
		return this.saturationFactor;
	}

	/** 0 for none up to 3 for master: the comparator signal and the saved tier on food. */
	public int level() {
		return this.ordinal();
	}

	public static SeasoningTier forScore(float score) {
		SeasoningTier tier = NONE;
		for (SeasoningTier candidate : values()) {
			if (score >= candidate.threshold) {
				tier = candidate;
			}
		}

		return tier;
	}

	public static SeasoningTier forLevel(int level) {
		SeasoningTier[] tiers = values();
		return tiers[Math.clamp(level, 0, tiers.length - 1)];
	}

	/** The seasoned cook time, never below one tick, rounded so a 100-tick recipe becomes 90, 80 and 70. */
	public int cookTime(int vanillaTicks) {
		if (this == NONE) {
			return vanillaTicks;
		}

		return Math.max(1, Math.round(vanillaTicks * this.cookTimeFactor));
	}

	public float saturation(float vanillaSaturation) {
		return vanillaSaturation * this.saturationFactor;
	}
}
