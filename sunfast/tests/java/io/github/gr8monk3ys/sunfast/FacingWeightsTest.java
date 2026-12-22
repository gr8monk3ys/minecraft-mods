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

	@Test
	void trunkMossIsStricterThanLichenAndVines() {
		assertEquals(1.0, FacingWeights.mossKeepChance("north"));
		assertEquals(0.25, FacingWeights.mossKeepChance("west"), 1e-9);
		assertEquals(1.0 / 9.0, FacingWeights.mossKeepChance("south"), 1e-9);
	}

	@Test
	void aFaceAlwaysGetsTheSameRollAndNeighboursDiffer() {
		assertEquals(FacingWeights.faceRoll(7L, 10, 64, -3, 2), FacingWeights.faceRoll(7L, 10, 64, -3, 2));
		int kept = 0;
		for (int x = 0; x < 100; x++) {
			for (int y = 0; y < 100; y++) {
				double roll = FacingWeights.faceRoll(7L, x, y, -3, 2);
				assertTrue(roll >= 0.0 && roll < 1.0);
				kept += roll < 0.25 ? 1 : 0;
			}
		}

		assertEquals(2500, kept, 200);
	}
}
