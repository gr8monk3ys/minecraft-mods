package io.github.gr8monk3ys.seasoned.cooking;

/**
 * One cooker's scores, one per {@link FoodGroup}. Immutable: every change returns a new value, which is what Fabric's
 * data attachments expect. The rules are in the design spec, rules 2 and 6.
 */
public record SeasoningScores(float meat, float fish, float vegetable, float other) {
	public static final float CAP = SeasoningTier.MASTER.threshold();
	public static final float GAIN_PER_COOK = 1.0F;
	public static final float WEAR_PER_OTHER_COOK = 0.99F;
	public static final float RAIN_KEEPS = 0.95F;
	public static final SeasoningScores EMPTY = new SeasoningScores(0, 0, 0, 0);

	public SeasoningScores {
		meat = clean(meat);
		fish = clean(fish);
		vegetable = clean(vegetable);
		other = clean(other);
	}

	private static float clean(float score) {
		return Float.isFinite(score) ? Math.clamp(score, 0.0F, CAP) : 0.0F;
	}

	public float score(FoodGroup group) {
		return switch (group) {
			case MEAT -> this.meat;
			case FISH -> this.fish;
			case VEGETABLE -> this.vegetable;
			case OTHER -> this.other;
		};
	}

	public SeasoningTier tier(FoodGroup group) {
		return SeasoningTier.forScore(this.score(group));
	}

	public SeasoningTier bestTier() {
		SeasoningTier best = SeasoningTier.NONE;
		for (FoodGroup group : FoodGroup.values()) {
			SeasoningTier tier = this.tier(group);
			if (tier.compareTo(best) > 0) {
				best = tier;
			}
		}

		return best;
	}

	/** After one item of {@code cooked} finishes: its group gains, every other group wears down a little. */
	public SeasoningScores afterCooking(FoodGroup cooked) {
		return new SeasoningScores(
			next(FoodGroup.MEAT, cooked, this.meat),
			next(FoodGroup.FISH, cooked, this.fish),
			next(FoodGroup.VEGETABLE, cooked, this.vegetable),
			next(FoodGroup.OTHER, cooked, this.other));
	}

	private static float next(FoodGroup group, FoodGroup cooked, float score) {
		return group == cooked ? score + GAIN_PER_COOK : score * WEAR_PER_OTHER_COOK;
	}

	/** After one rain check on a lit campfire. */
	public SeasoningScores afterRain() {
		return new SeasoningScores(this.meat * RAIN_KEEPS, this.fish * RAIN_KEEPS, this.vegetable * RAIN_KEEPS, this.other * RAIN_KEEPS);
	}

	public boolean isEmpty() {
		return this.meat == 0 && this.fish == 0 && this.vegetable == 0 && this.other == 0;
	}
}
