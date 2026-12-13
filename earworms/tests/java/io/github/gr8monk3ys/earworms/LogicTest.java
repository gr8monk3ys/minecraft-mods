package io.github.gr8monk3ys.earworms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.earworms.logic.Discount;
import io.github.gr8monk3ys.earworms.logic.Memory;
import io.github.gr8monk3ys.earworms.logic.Tune;
import io.github.gr8monk3ys.earworms.logic.TuneSplitter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LogicTest {
	private static final Tune MARY = new Tune(List.of(4, 2, 0, 2, 4, 4, 4));

	@Test
	void aGapEndsATune() {
		TuneSplitter splitter = new TuneSplitter();
		long t = 0;
		for (int note : MARY.pitches()) {
			assertTrue(splitter.add(note, t).isEmpty());
			t += 5;
		}

		assertTrue(splitter.flush(t + 10).isEmpty(), "still within the gap");
		assertEquals(Optional.of(MARY), splitter.flush(t - 5 + TuneSplitter.GAP_TICKS));
		assertTrue(splitter.isEmpty());
	}

	@Test
	void aNoteAfterTheGapStartsTheNextTune() {
		TuneSplitter splitter = new TuneSplitter();
		splitter.add(1, 0);
		splitter.add(2, 5);
		splitter.add(3, 10);
		assertEquals(Optional.of(new Tune(List.of(1, 2, 3))), splitter.add(9, 40));
	}

	@Test
	void twoNotesAreNotATuneAndSixteenIsTheMost() {
		TuneSplitter splitter = new TuneSplitter();
		splitter.add(1, 0);
		splitter.add(2, 5);
		assertTrue(splitter.flush(100).isEmpty());
		for (int i = 0; i < 30; i++) {
			splitter.add(i % 25, i);
		}

		assertEquals(Tune.MAX_NOTES, splitter.flush(1000).orElseThrow().pitches().size());
	}

	@Test
	void aVillagerLearnsOnTheThirdHearing() {
		Memory memory = new Memory();
		assertFalse(memory.hear(MARY));
		assertFalse(memory.hear(MARY));
		assertEquals(2, memory.timesHeard(MARY));
		assertTrue(memory.hear(MARY));
		assertEquals(List.of(MARY), memory.known());
		assertFalse(memory.hear(MARY), "hearing a known tune changes nothing");
	}

	@Test
	void aVillagerKnowsFourTunesAtMost() {
		Memory memory = new Memory();
		for (int i = 0; i < 6; i++) {
			memory.learn(new Tune(List.of(i, i, i)));
		}

		assertEquals(Memory.MAX_KNOWN, memory.known().size());
		assertEquals(new Tune(List.of(2, 2, 2)), memory.known().get(0));
	}

	@Test
	void theWriterOfTheThirdHearingIsRemembered() {
		UUID alex = UUID.randomUUID();
		UUID sam = UUID.randomUUID();
		Memory memory = new Memory();
		memory.hear(MARY, Optional.of(sam));
		memory.hear(MARY, Optional.empty());
		memory.hear(MARY, Optional.of(alex));
		assertTrue(memory.knowsTuneBy(alex));
		assertFalse(memory.knowsTuneBy(sam));
	}

	@Test
	void aSavedMemoryComesBackTheSame() {
		Memory memory = new Memory();
		memory.learn(MARY, Optional.of(UUID.randomUUID()));
		memory.hear(new Tune(List.of(1, 2, 3)));
		Memory copy = new Memory(memory.knownTunes(), memory.heard());
		assertEquals(memory.knownTunes(), copy.knownTunes());
		assertEquals(Map.of(new Tune(List.of(1, 2, 3)), 1), copy.heard());
	}

	@Test
	void theDiscountIsCappedAndNeverFree() {
		assertEquals(1, Discount.amount(10, 10));
		assertEquals(0, Discount.amount(1, 25));
		assertEquals(1, Discount.amount(2, 25));
		assertEquals(16, Discount.amount(64, 25));
		assertEquals(16, Discount.amount(64, 90), "the rule can't go past 25%");
		assertEquals(0, Discount.amount(64, 0));
	}

	@Test
	void notePitchesMatchVanilla() {
		assertEquals(0.5F, Tune.pitchOf(0), 1e-6);
		assertEquals(1.0F, Tune.pitchOf(12), 1e-6);
		assertEquals(2.0F, Tune.pitchOf(24), 1e-6);
	}
}
