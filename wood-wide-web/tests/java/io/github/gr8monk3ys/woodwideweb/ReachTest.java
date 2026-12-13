package io.github.gr8monk3ys.woodwideweb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.woodwideweb.logic.Growth;
import io.github.gr8monk3ys.woodwideweb.logic.Reach;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReachTest {
	@Test
	void twelveBlocksLinkAndThirteenDoNot() {
		assertTrue(Reach.within(new int[] {0, 0, 0}, new int[] {12, 0, 0}, 12));
		assertFalse(Reach.within(new int[] {0, 0, 0}, new int[] {13, 0, 0}, 12));
		assertTrue(Reach.within(new int[] {0, 0, 0}, new int[] {8, 0, 8}, 12));
		assertFalse(Reach.within(new int[] {0, 0, 0}, new int[] {9, 0, 9}, 12));
		assertFalse(Reach.within(new int[] {0, 0, 0}, new int[] {1, 7, 0}, 12));
	}

	@Test
	void theNetworkFollowsLinkByLink() {
		List<int[]> trees = List.of(new int[] {0, 0, 0}, new int[] {10, 0, 0}, new int[] {20, 0, 0}, new int[] {40, 0, 0});
		assertEquals(3, Reach.network(trees, 0, 12).size());
		assertEquals(1, Reach.network(trees, 3, 12).size());
	}

	@Test
	void theNetworkIsCapped() {
		List<int[]> trees = new ArrayList<>();
		for (int i = 0; i < 100; i++) {
			trees.add(new int[] {i * 5, 0, 0});
		}

		assertEquals(Reach.MAX_TREES, Reach.network(trees, 0, 12).size());
	}

	@Test
	void growthChances() {
		assertEquals(0.0, Growth.extraChance(false, true, 100));
		assertEquals(1.0 / 7.0, Growth.extraChance(true, false, 100), 1e-9);
		assertEquals(2.0 / 7.0, Growth.extraChance(true, true, 100), 1e-9);
		assertEquals(1.0 / 7.0, Growth.extraChance(true, true, 0), 1e-9);
		assertTrue(Growth.extraChance(true, true, 100000) <= 1.0 - Growth.VANILLA);
	}
}
