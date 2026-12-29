package io.github.gr8monk3ys.hitchhikers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.hitchhikers.logic.Odds;
import org.junit.jupiter.api.Test;

/** Design spec rules 1 and 2. */
class OddsTest {
	@Test
	void aFullFleeceCarriesMostAndBareSkinNothing() {
		assertEquals(4, Odds.room(true, false, false));
		assertEquals(1, Odds.room(true, true, false));
		assertEquals(2, Odds.room(false, false, true));
		assertEquals(0, Odds.room(false, false, false));
	}

	@Test
	void seedsStickSoonerThanTheyFall() {
		assertTrue(Odds.STICK > 4 * Odds.FALL);
	}
}
