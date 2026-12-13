package io.github.gr8monk3ys.earworms.logic;

/** The reward for a villager knowing your tune (design spec rule 6): one discount per villager, however many tunes. */
public final class Discount {
	/** The game rule can't set more than this, so tunes never make trades free. */
	public static final int MAX_PERCENT = 25;

	private Discount() {
	}

	/** How many items to take off a price of {@code cost}: at least one when a discount applies, never down to 0. */
	public static int amount(int cost, int percent) {
		int pct = Math.max(0, Math.min(MAX_PERCENT, percent));
		if (pct == 0 || cost <= 1) {
			return 0;
		}

		int off = Math.max(1, (int) Math.floor(cost * pct / 100.0));
		return Math.min(off, cost - 1);
	}
}
