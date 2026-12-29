package io.github.gr8monk3ys.rootbridges;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.rootbridges.logic.RootSearch;
import io.github.gr8monk3ys.rootbridges.logic.RootSearch.Kind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Design spec rule 3: a bridge lives while a mangrove with leaves feeds it. */
class RootSearchTest {
	private final Map<List<Integer>, Kind> blocks = new HashMap<>();

	private void put(int x, int y, int z, Kind kind) {
		this.blocks.put(List.of(x, y, z), kind);
	}

	private boolean fed(int x, int y, int z) {
		return RootSearch.reachesLivingTree((a, b, c) -> this.blocks.getOrDefault(List.of(a, b, c), Kind.OTHER), x, y, z);
	}

	/** Roots at x 0, a trunk over them with leaves on top, and a bridge of {@code length} going out from x 1. */
	private void tree(int length) {
		put(0, 0, 0, Kind.ROOT);
		for (int y = 1; y <= 5; y++) {
			put(0, y, 0, Kind.TRUNK);
		}

		put(0, 6, 0, Kind.LEAVES);
		for (int x = 1; x <= length; x++) {
			put(x, 0, 0, Kind.ROOT);
		}
	}

	@Test
	void theFarEndOfABridgeIsFed() {
		tree(60);
		assertTrue(fed(60, 0, 0));
	}

	@Test
	void aBreakCutsOffWhatIsPastIt() {
		tree(10);
		this.blocks.remove(List.of(5, 0, 0));
		assertTrue(fed(4, 0, 0));
		assertFalse(fed(6, 0, 0));
	}

	@Test
	void aFelledOrBareTreeFeedsNothing() {
		tree(4);
		this.blocks.remove(List.of(0, 6, 0));
		assertFalse(fed(4, 0, 0));
		tree(4);
		for (int y = 1; y <= 5; y++) {
			this.blocks.remove(List.of(0, y, 0));
		}

		assertFalse(fed(4, 0, 0));
	}

	@Test
	void theSearchStopsInAHugeTangle() {
		for (int x = 0; x < 40; x++) {
			for (int z = 0; z < 40; z++) {
				put(x, 0, z, Kind.ROOT);
			}
		}

		assertFalse(fed(20, 0, 20));
	}
}
