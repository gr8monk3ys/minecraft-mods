package io.github.gr8monk3ys.earworms.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Groups notes into tunes: a gap of {@link #GAP_TICKS} or more ends one (design spec rule 1). Notes past the sixteenth
 * are dropped; fewer than three notes are not a tune.
 */
public final class TuneSplitter {
	public static final int GAP_TICKS = 20;

	private final List<Integer> notes = new ArrayList<>();
	private long last = Long.MIN_VALUE;

	/** Adds a note played at {@code tick}; returns the tune it ended, if the gap since the last note ended one. */
	public Optional<Tune> add(int pitch, long tick) {
		Optional<Tune> ended = this.flush(tick);
		if (this.notes.size() < Tune.MAX_NOTES) {
			this.notes.add(pitch);
		}

		this.last = tick;
		return ended;
	}

	/** Returns the tune in progress if nothing has been played for the gap, and starts over. */
	public Optional<Tune> flush(long now) {
		if (this.notes.isEmpty() || now - this.last < GAP_TICKS) {
			return Optional.empty();
		}

		Optional<Tune> tune = this.notes.size() >= Tune.MIN_NOTES ? Optional.of(new Tune(this.notes)) : Optional.empty();
		this.notes.clear();
		return tune;
	}

	public boolean isEmpty() {
		return this.notes.isEmpty();
	}
}
