package io.github.gr8monk3ys.rootbridges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.rootbridges.logic.Footing;
import io.github.gr8monk3ys.rootbridges.logic.Pace;
import org.junit.jupiter.api.Test;

/** Design spec rules 5 and 8. */
class PaceAndFootingTest {
	@Test
	void thinRootsHoldSmallAnimalsOnly() {
		assertTrue(Footing.thinRootsHold(0.4, 0.7), "chicken");
		assertTrue(Footing.thinRootsHold(0.6, 0.7), "cat");
		assertTrue(Footing.thinRootsHold(0.6, 0.85), "wolf");
		assertTrue(Footing.thinRootsHold(0.25, 0.25), "dropped item");
		assertFalse(Footing.thinRootsHold(0.6, 1.8), "player");
		assertFalse(Footing.thinRootsHold(0.6, 1.5), "sneaking player");
		assertFalse(Footing.thinRootsHold(0.9, 0.9), "pig");
		assertFalse(Footing.thinRootsHold(1.4, 0.9), "spider");
	}

	/** The store page tells players about eleven minutes a block: creeping over it, then knitting before the next. */
	@Test
	void aBlockOfBridgeTakesAboutElevenMinutes() {
		double minutesBetweenRandomTicks = 4096.0 / 3 / 20 / 60;
		assertEquals(11.5, minutesBetweenRandomTicks / Pace.CREEP + minutesBetweenRandomTicks / Pace.KNIT, 0.5);
	}

	@Test
	void theGameRuleScalesEveryChance() {
		assertEquals(Pace.CREEP, Pace.chance(Pace.CREEP, 100), 1e-9);
		assertEquals(Pace.CREEP / 2, Pace.chance(Pace.CREEP, 50), 1e-9);
		assertEquals(0.0, Pace.chance(Pace.CREEP, 0), 1e-9);
		assertEquals(1.0, Pace.chance(Pace.CREEP, 10_000), 1e-9);
	}
}
