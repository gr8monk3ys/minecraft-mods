package io.github.gr8monk3ys.speakingtubes.network;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Finds the mouths a vibration entering one mouth can reach, by the path rules in the design spec. */
public final class TubeSearch {
	private TubeSearch() {
	}

	public record Result<N>(Map<N, TubeAge> mouths, int visited, boolean capped) {
	}

	private record Step<N>(N node, TubeAge oldest, int length) {
	}

	/**
	 * Every mouth other than {@code start} with a path from {@code start} that is short enough for its oldest tube and
	 * whose oldest tube carries {@code loudness}. Each mouth maps to the youngest such path age.
	 *
	 * @param maxVisited how many distinct tubes the search may look at before it stops
	 */
	public static <N> Result<N> mouthsReachable(TubeView<N> view, N start, Loudness loudness, int maxVisited) {
		Map<N, TubeAge> mouths = new LinkedHashMap<>();
		TubeAge startAge = view.age(start);
		TubeAge oldestAllowed = TubeAge.oldestCarrying(loudness);
		if (startAge == null || startAge.ordinal() > oldestAllowed.ordinal() || maxVisited <= 0) {
			return new Result<>(mouths, 0, false);
		}

		// The youngest path age found so far at each tube. Steps come out of the queue in order of length, so a later
		// step to the same tube that is no younger can't do better and is dropped.
		Map<N, TubeAge> youngest = new HashMap<>();
		ArrayDeque<Step<N>> queue = new ArrayDeque<>();
		youngest.put(start, startAge);
		queue.add(new Step<>(start, startAge, 1));
		boolean capped = false;

		while (!queue.isEmpty()) {
			Step<N> step = queue.poll();
			if (youngest.get(step.node()) != step.oldest()) {
				continue;
			}

			if (!step.node().equals(start) && view.isMouth(step.node())) {
				mouths.merge(step.node(), step.oldest(), (a, b) -> a.ordinal() <= b.ordinal() ? a : b);
			}

			for (N next : view.connections(step.node())) {
				TubeAge age = view.age(next);
				if (age == null || age.ordinal() > oldestAllowed.ordinal()) {
					continue;
				}

				TubeAge oldest = step.oldest().olderOf(age);
				int length = step.length() + 1;
				if (length > oldest.range()) {
					continue;
				}

				TubeAge seen = youngest.get(next);
				if (seen != null && seen.ordinal() <= oldest.ordinal()) {
					continue;
				}

				if (seen == null && youngest.size() >= maxVisited) {
					capped = true;
					continue;
				}

				youngest.put(next, oldest);
				queue.add(new Step<>(next, oldest, length));
			}
		}

		return new Result<>(mouths, youngest.size(), capped);
	}
}
