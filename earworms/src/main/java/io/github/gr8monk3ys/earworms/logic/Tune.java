package io.github.gr8monk3ys.earworms.logic;

import java.util.List;

/** A tune: the note block pitches (0 to 24) in the order they were played, at most {@link #MAX_NOTES}. */
public record Tune(List<Integer> pitches) {
	public static final int MAX_NOTES = 16;
	public static final int MIN_NOTES = 3;

	public Tune {
		pitches = List.copyOf(pitches.size() > MAX_NOTES ? pitches.subList(0, MAX_NOTES) : pitches);
	}

	/** The pitch to play note {@code i} at, as vanilla's note block does: 2^((note - 12) / 12). */
	public static float pitchOf(int note) {
		return (float) Math.pow(2.0, (note - 12) / 12.0);
	}
}
