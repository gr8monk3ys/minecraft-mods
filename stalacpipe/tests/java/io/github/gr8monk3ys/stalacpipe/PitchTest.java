package io.github.gr8monk3ys.stalacpipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.stalacpipe.logic.Pitch;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Design spec rule 2. */
class PitchTest {
	@Test
	void everyNoteIsOneLengthAndOneShave() {
		Set<Integer> notes = new HashSet<>();
		for (int length = 1; length <= Pitch.LONGEST; length++) {
			for (int shave = 0; shave < Pitch.SHAVES; shave++) {
				int note = Pitch.note(length, shave);
				assertTrue(note >= 0 && note <= 23, "note " + note);
				assertTrue(notes.add(note), "two stones share note " + note);
			}
		}

		assertEquals(24, notes.size());
	}

	@Test
	void longerIsLowerAndShavingIsHigher() {
		for (int length = 2; length <= Pitch.LONGEST; length++) {
			assertTrue(Pitch.note(length, 2) < Pitch.note(length - 1, 0));
		}

		assertEquals(Pitch.note(4, 0) + 1, Pitch.note(4, 1));
		assertEquals(Pitch.note(8, 0), Pitch.note(20, 0));
	}

	@Test
	void speedsMatchNoteBlocks() {
		assertEquals(0.5F, Pitch.speed(0), 1e-6);
		assertEquals(1.0F, Pitch.speed(12), 1e-6);
	}

	@Test
	void aLongerFallTakesLonger() {
		assertEquals(7, Pitch.fallTicks(1));
		assertEquals(20, Pitch.fallTicks(8));
		assertEquals(0, Pitch.fallTicks(-1));
	}
}
