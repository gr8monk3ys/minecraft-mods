package io.github.gr8monk3ys.woodwideweb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.woodwideweb.logic.TreeShape;
import io.github.gr8monk3ys.woodwideweb.logic.TreeShape.Kind;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TreeShapeTest {
	private final Map<String, Kind> blocks = new HashMap<>();
	private final TreeShape.World world = (x, y, z) -> this.blocks.getOrDefault(x + "," + y + "," + z, Kind.OTHER);

	private void put(int x, int y, int z, Kind kind) {
		this.blocks.put(x + "," + y + "," + z, kind);
	}

	private void trunk(int x, int z, int height) {
		for (int y = 0; y < height; y++) {
			put(x, y, z, Kind.LOG);
		}
	}

	private void canopy(int x, int y, int z) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (this.blocks.get((x + dx) + "," + y + "," + (z + dz)) == null) {
					put(x + dx, y, z + dz, Kind.LEAVES);
				}
			}
		}
	}

	@Test
	void aPillarWithoutLeavesIsNotATree() {
		trunk(0, 0, 6);
		TreeShape.Result result = TreeShape.follow(this.world, 0, 0, 0);
		assertEquals(6, result.logs());
		assertFalse(result.isTree());
	}

	@Test
	void aSmallOakIsATreeButNotAMother() {
		trunk(0, 0, 5);
		canopy(0, 3, 0);
		canopy(0, 4, 0);
		TreeShape.Result result = TreeShape.follow(this.world, 0, 0, 0);
		assertTrue(result.isTree());
		assertFalse(result.isMother());
	}

	@Test
	void aTwoByTwoTrunkIsAMother() {
		for (int x = 0; x <= 1; x++) {
			for (int z = 0; z <= 1; z++) {
				trunk(x, z, 4);
			}
		}

		canopy(0, 4, 0);
		TreeShape.Result result = TreeShape.follow(this.world, 1, 0, 1);
		assertTrue(result.twoByTwo());
		assertTrue(result.isMother());
	}

	@Test
	void twentyLogsMakeAMotherAndNineteenDoNot() {
		trunk(0, 0, 19);
		canopy(0, 18, 0);
		assertFalse(TreeShape.follow(this.world, 0, 0, 0).isMother());
		put(0, 19, 0, Kind.LOG);
		assertTrue(TreeShape.follow(this.world, 0, 0, 0).isMother());
	}

	@Test
	void diagonalBranchesCountAndTheSearchIsCapped() {
		trunk(0, 0, 3);
		put(1, 3, 1, Kind.LOG);
		canopy(1, 4, 1);
		assertEquals(4, TreeShape.follow(this.world, 0, 0, 0).logs());
		trunk(5, 5, 400);
		assertEquals(TreeShape.MAX_LOGS, TreeShape.follow(this.world, 5, 0, 5).logs());
	}

	@Test
	void notALogIsNothing() {
		assertEquals(0, TreeShape.follow(this.world, 0, 0, 0).logs());
	}
}
