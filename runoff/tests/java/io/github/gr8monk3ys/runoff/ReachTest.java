package io.github.gr8monk3ys.runoff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.runoff.logic.Reach;
import org.junit.jupiter.api.Test;

/** Design spec rule 3. */
class ReachTest {
	@Test
	void everyLengthTurnsUpAboutAsOften() {
		int[] seen = new int[Reach.LONGEST + 1];
		for (int x = -50; x < 50; x++) {
			for (int side = 0; side < 4; side++) {
				seen[Reach.at(x, 70, -x * 3, side)]++;
			}
		}

		for (int length = Reach.SHORTEST; length <= Reach.LONGEST; length++) {
			assertTrue(seen[length] > 60, length + " blocks came up " + seen[length] + " times of 400");
		}
	}

	@Test
	void aSpotKeepsItsLength() {
		assertEquals(Reach.at(12, 64, -8, 2), Reach.at(12, 64, -8, 2));
	}
}
