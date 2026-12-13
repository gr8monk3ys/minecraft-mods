package io.github.gr8monk3ys.earworms.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** What one villager has heard and knows (design spec rules 2 and 4). */
public final class Memory {
	public static final int LEARN_AFTER = 3;
	public static final int MAX_KNOWN = 4;
	/** Tunes heard fewer than three times; the oldest is forgotten past this many. */
	public static final int MAX_HEARING = 8;

	private final Map<Tune, Integer> heard = new LinkedHashMap<>();
	private final List<Known> known = new ArrayList<>();

	public Memory() {
	}

	public Memory(List<Known> known, Map<Tune, Integer> heard) {
		this.known.addAll(known);
		this.heard.putAll(heard);
	}

	/** Hears a tune once; returns whether that made the villager learn it. */
	public boolean hear(Tune tune, Optional<UUID> writer) {
		if (this.knows(tune)) {
			return false;
		}

		int times = this.heard.merge(tune, 1, Integer::sum);
		if (times >= LEARN_AFTER) {
			this.heard.remove(tune);
			this.learn(tune, writer);
			return true;
		}

		while (this.heard.size() > MAX_HEARING) {
			this.heard.remove(this.heard.keySet().iterator().next());
		}

		return false;
	}

	public boolean hear(Tune tune) {
		return this.hear(tune, Optional.empty());
	}

	/** Knows a tune straight away; returns whether it was new. The oldest tune is forgotten past four. */
	public boolean learn(Tune tune, Optional<UUID> writer) {
		if (this.knows(tune)) {
			return false;
		}

		this.known.add(new Known(tune, writer));
		while (this.known.size() > MAX_KNOWN) {
			this.known.remove(0);
		}

		return true;
	}

	public boolean learn(Tune tune) {
		return this.learn(tune, Optional.empty());
	}

	public boolean knows(Tune tune) {
		return this.known.stream().anyMatch(k -> k.tune().equals(tune));
	}

	/** Whether this villager knows a tune that {@code player} wrote: the discount of spec rule 6. */
	public boolean knowsTuneBy(UUID player) {
		return this.known.stream().anyMatch(k -> k.writer().filter(player::equals).isPresent());
	}

	public List<Known> knownTunes() {
		return List.copyOf(this.known);
	}

	public List<Tune> known() {
		return this.known.stream().map(Known::tune).toList();
	}

	public Map<Tune, Integer> heard() {
		return new LinkedHashMap<>(this.heard);
	}

	public int timesHeard(Tune tune) {
		return this.heard.getOrDefault(tune, 0);
	}

	public boolean isEmpty() {
		return this.known.isEmpty() && this.heard.isEmpty();
	}
}
