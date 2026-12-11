package io.github.gr8monk3ys.speakingtubes.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TubeSearchTest {
	/** Tubes named by strings, joined by edges, each with an age. */
	private static final class Graph implements TubeView<String> {
		private final Map<String, TubeAge> ages = new HashMap<>();
		private final Map<String, List<String>> edges = new HashMap<>();

		Graph tube(String name, TubeAge age) {
			this.ages.put(name, age);
			this.edges.computeIfAbsent(name, n -> new ArrayList<>());
			return this;
		}

		Graph join(String a, String b) {
			this.edges.get(a).add(b);
			this.edges.get(b).add(a);
			return this;
		}

		/** A line of {@code count} tubes named prefix0..prefix(count-1), all of one age. */
		Graph line(String prefix, int count, TubeAge age) {
			for (int i = 0; i < count; i++) {
				this.tube(prefix + i, age);
				if (i > 0) {
					this.join(prefix + (i - 1), prefix + i);
				}
			}

			return this;
		}

		@Override
		public TubeAge age(String node) {
			return this.ages.get(node);
		}

		@Override
		public Iterable<String> connections(String node) {
			return this.edges.getOrDefault(node, List.of());
		}

		@Override
		public boolean isMouth(String node) {
			return this.edges.getOrDefault(node, List.of()).size() <= 1;
		}
	}

	private static Map<String, TubeAge> reach(Graph graph, String start, Loudness loudness) {
		return TubeSearch.mouthsReachable(graph, start, loudness, 10_000).mouths();
	}

	@Test
	void freshCopperCarriesSixtyFourTubesAndNotSixtyFive() {
		assertEquals(Map.of("t63", TubeAge.COPPER), reach(new Graph().line("t", 64, TubeAge.COPPER), "t0", Loudness.QUIET));
		assertEquals(Map.of(), reach(new Graph().line("t", 65, TubeAge.COPPER), "t0", Loudness.QUIET));
	}

	@Test
	void eachAgeHasItsRange() {
		for (TubeAge age : TubeAge.values()) {
			Map<String, TubeAge> fits = reach(new Graph().line("t", age.range(), age), "t0", Loudness.MUSIC);
			assertEquals(Map.of("t" + (age.range() - 1), age), fits, age.name());
			assertEquals(Map.of(), reach(new Graph().line("t", age.range() + 1, age), "t0", Loudness.MUSIC), age.name());
		}
	}

	@Test
	void theOldestTubeSetsThePathsAge() {
		// 40 tubes is fine for copper but too long for weathered, so one weathered tube in the middle breaks it.
		Graph graph = new Graph().line("t", 40, TubeAge.COPPER);
		graph.tube("t20", TubeAge.WEATHERED);
		assertEquals(Map.of(), reach(graph, "t0", Loudness.MUSIC));

		Graph shorter = new Graph().line("t", 30, TubeAge.COPPER);
		shorter.tube("t10", TubeAge.WEATHERED);
		assertEquals(Map.of("t29", TubeAge.WEATHERED), reach(shorter, "t0", Loudness.LOUD));
	}

	@Test
	void filtersFollowAge() {
		assertTrue(TubeAge.COPPER.carries(Loudness.QUIET));
		assertTrue(TubeAge.EXPOSED.carries(Loudness.QUIET));
		assertTrue(!TubeAge.WEATHERED.carries(Loudness.QUIET) && TubeAge.WEATHERED.carries(Loudness.LOUD) && TubeAge.WEATHERED.carries(Loudness.MUSIC));
		assertTrue(!TubeAge.OXIDIZED.carries(Loudness.LOUD) && TubeAge.OXIDIZED.carries(Loudness.MUSIC));
	}

	@Test
	void anOldTubeBlocksWhatItCantCarry() {
		Graph graph = new Graph().line("t", 10, TubeAge.COPPER);
		graph.tube("t5", TubeAge.OXIDIZED);
		assertEquals(Map.of(), reach(graph, "t0", Loudness.QUIET));
		assertEquals(Map.of(), reach(graph, "t0", Loudness.LOUD));
		assertEquals(Map.of("t9", TubeAge.OXIDIZED), reach(graph, "t0", Loudness.MUSIC));
	}

	@Test
	void aLongerYoungerDetourWinsOverAShortOldPath() {
		// Short path a-o-b through an oxidized tube, long path a-d0..d9-b all copper.
		Graph graph = new Graph().tube("a", TubeAge.COPPER).tube("b", TubeAge.COPPER).tube("o", TubeAge.OXIDIZED)
			.join("a", "o").join("o", "b").line("d", 10, TubeAge.COPPER).join("a", "d0").join("d9", "b");
		graph.tube("ma", TubeAge.COPPER).join("ma", "a");
		graph.tube("mb", TubeAge.COPPER).join("mb", "b");
		assertEquals(Map.of("mb", TubeAge.COPPER), reach(graph, "ma", Loudness.QUIET));
		assertEquals(Map.of("mb", TubeAge.COPPER), reach(graph, "ma", Loudness.MUSIC));
	}

	@Test
	void aBranchReachesEveryMouth() {
		Graph graph = new Graph().line("a", 5, TubeAge.COPPER).line("b", 5, TubeAge.EXPOSED).line("c", 5, TubeAge.COPPER)
			.join("a4", "b0").join("a4", "c0");
		assertEquals(Map.of("b4", TubeAge.EXPOSED, "c4", TubeAge.COPPER), reach(graph, "a0", Loudness.QUIET));
	}

	@Test
	void aLoopDoesNotRunForever() {
		Graph graph = new Graph().line("r", 8, TubeAge.COPPER).join("r7", "r0");
		graph.tube("m", TubeAge.COPPER).join("m", "r3");
		graph.tube("n", TubeAge.COPPER).join("n", "r6");
		assertEquals(Map.of("n", TubeAge.COPPER), reach(graph, "m", Loudness.QUIET));
	}

	@Test
	void theSizeCapStopsTheSearch() {
		TubeSearch.Result<String> result = TubeSearch.mouthsReachable(new Graph().line("t", 50, TubeAge.COPPER), "t0", Loudness.QUIET, 20);
		assertEquals(Map.of(), result.mouths());
		assertEquals(20, result.visited());
		assertTrue(result.capped());
	}

	@Test
	void aLoneTubeReachesNothing() {
		assertEquals(Map.of(), reach(new Graph().tube("t", TubeAge.COPPER), "t", Loudness.QUIET));
	}

	@Test
	void anOldMouthCantSendWhatItCantCarry() {
		Graph graph = new Graph().line("t", 5, TubeAge.COPPER);
		graph.tube("t0", TubeAge.WEATHERED);
		assertEquals(Map.of(), reach(graph, "t0", Loudness.QUIET));
		assertEquals(Map.of("t4", TubeAge.WEATHERED), reach(graph, "t0", Loudness.LOUD));
	}
}
