package io.github.gr8monk3ys.inunison;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.inunison.logic.Rhythm;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Design spec rules 1 to 3. */
class RhythmTest {
	/** Runs nights over a group where everyone sees everyone; returns how many until all are settled. */
	private static int nightsToSettle(List<Double> beats) {
		for (int night = 0; night < 40; night++) {
			boolean all = true;
			List<Double> next = new ArrayList<>();
			double middle = Rhythm.middle(beats);
			for (int i = 0; i < beats.size(); i++) {
				List<Double> others = new ArrayList<>(beats);
				others.remove(i);
				all &= Rhythm.settled(beats.get(i), others);
				next.add(Rhythm.afterNight(beats.get(i), middle));
			}

			if (all) {
				return night;
			}

			beats = next;
		}

		return 40;
	}

	@Test
	void aBankOfBushesSettlesInAFewNights() {
		int most = 0;
		int total = 0;
		for (int bank = 0; bank < 200; bank++) {
			List<Double> beats = new ArrayList<>();
			for (int i = 0; i < 6; i++) {
				beats.add(Rhythm.first(bank * 31 + i * 3, 64, i * 2));
			}

			int nights = nightsToSettle(beats);
			most = Math.max(most, nights);
			total += nights;
		}

		assertTrue(total / 200.0 > 3.0 && total / 200.0 < 6.0, "nights on average: " + total / 200.0);
		assertTrue(most <= 7, "the slowest bank took " + most);
	}

	@Test
	void evenlySpreadBushesStillSettle() {
		assertTrue(nightsToSettle(List.of(0.0, 40.0)) < 8);
		assertTrue(nightsToSettle(List.of(0.0, 20.0, 40.0, 60.0)) < 8);
	}

	@Test
	void theShortWayRoundIsTheWayRound() {
		assertEquals(4.0, Rhythm.ahead(78.0, 2.0), 1e-9);
		assertEquals(-4.0, Rhythm.ahead(2.0, 78.0), 1e-9);
		assertTrue(Rhythm.settled(79.5, List.of(0.5)));
	}

	@Test
	void oneBushAloneIsNeverSettled() {
		assertFalse(Rhythm.settled(10.0, List.of()));
	}

	@Test
	void aBushFlashesOncePerPeriod() {
		int flashes = 0;
		for (long time = 1000; time < 1000 + 5L * Rhythm.PERIOD; time++) {
			flashes += Rhythm.flashesAt(79.9, time) ? 1 : 0;
		}

		assertEquals(5, flashes);
	}
}
