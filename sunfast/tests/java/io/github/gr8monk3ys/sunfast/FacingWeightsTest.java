package io.github.gr8monk3ys.sunfast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.sunfast.north.FacingWeights;
import org.junit.jupiter.api.Test;

class FacingWeightsTest {
	@Test
	void northIsAlwaysKeptAndSouthAThirdOfTheTime() {
		assertEquals(1.0, FacingWeights.keepChance("north"));
		assertEquals(1.0 / 3.0, FacingWeights.keepChance("south"), 1e-9);
		assertEquals(0.5, FacingWeights.keepChance("east"), 1e-9);
		assertEquals(FacingWeights.keepChance("east"), FacingWeights.keepChance("west"));
	}

	@Test
	void northBeatsSouthAtLeastTwoToOne() {
		assertTrue(FacingWeights.keepChance("north") / FacingWeights.keepChance("south") >= 2.0);
	}

	@Test
	void everyChanceIsAProbability() {
		for (String direction : new String[] {"north", "south", "east", "west", "up", "down"}) {
			double chance = FacingWeights.keepChance(direction);
			assertTrue(chance > 0 && chance <= 1, direction);
		}
	}
}
