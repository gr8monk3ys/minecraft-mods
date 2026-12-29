package io.github.gr8monk3ys.stalacpipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.stalacpipe.logic.Beat;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Design spec rule 5. */
class BeatTest {
	@Test
	void everyStoneDripsOnceAnInterval() {
		for (long stone = 0; stone < 50; stone++) {
			for (int round = 0; round < 20; round++) {
				int drips = 0;
				for (int tick = 0; tick < 160; tick++) {
					drips += Beat.dripsAt(stone * 4096, round * 160L + tick, 160) ? 1 : 0;
				}

				assertEquals(1, drips, "stone " + stone + " round " + round);
			}
		}
	}

	@Test
	void neighboursAndRoundsFallAtDifferentMoments() {
		Set<Long> stones = new HashSet<>();
		Set<Long> rounds = new HashSet<>();
		for (long tick = 0; tick < 160; tick++) {
			for (long i = 0; i < 40; i++) {
				if (Beat.dripsAt(i, tick, 160)) {
					stones.add(tick);
				}

				if (Beat.dripsAt(7, i * 160 + tick, 160)) {
					rounds.add(tick);
				}
			}
		}

		assertTrue(stones.size() > 25, "moments for 40 stones: " + stones.size());
		assertTrue(rounds.size() > 25, "moments for 40 rounds: " + rounds.size());
	}
}
