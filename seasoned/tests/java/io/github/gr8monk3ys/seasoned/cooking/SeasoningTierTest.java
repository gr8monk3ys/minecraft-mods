package io.github.gr8monk3ys.seasoned.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class SeasoningTierTest {
	@Test
	void cookTimesFollowTheTable() {
		// A smoker's 100-tick recipe and a campfire's 600.
		assertEquals(100, SeasoningTier.NONE.cookTime(100));
		assertEquals(90, SeasoningTier.LIGHTLY.cookTime(100));
		assertEquals(80, SeasoningTier.WELL.cookTime(100));
		assertEquals(70, SeasoningTier.MASTER.cookTime(100));
		assertEquals(420, SeasoningTier.MASTER.cookTime(600));
	}

	@Test
	void cookTimeNeverDropsToZero() {
		assertEquals(1, SeasoningTier.MASTER.cookTime(1));
	}

	@Test
	void saturationFollowsTheTable() {
		assertEquals(6.0F, SeasoningTier.NONE.saturation(6.0F), 0.0001F);
		assertEquals(6.6F, SeasoningTier.LIGHTLY.saturation(6.0F), 0.0001F);
		assertEquals(7.8F, SeasoningTier.MASTER.saturation(6.0F), 0.0001F);
	}

	@Test
	void levelsRoundTrip() {
		for (SeasoningTier tier : SeasoningTier.values()) {
			assertSame(tier, SeasoningTier.forLevel(tier.level()));
		}

		assertSame(SeasoningTier.MASTER, SeasoningTier.forLevel(9));
		assertSame(SeasoningTier.NONE, SeasoningTier.forLevel(-1));
	}
}
