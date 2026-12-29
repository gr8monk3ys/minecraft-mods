package io.github.gr8monk3ys.rootbridges.logic;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Follows roots back to the tree that feeds them (design spec rule 3). */
public final class RootSearch {
	/** What the search needs to know about a block. */
	public enum Kind {
		/** A mangrove log. */
		TRUNK,
		/** Mangrove roots, muddy or not, and this mod's living roots. */
		ROOT,
		/** Mangrove leaves. */
		LEAVES,
		OTHER
	}

	/** The world, as the search sees it. */
	@FunctionalInterface
	public interface World {
		Kind at(int x, int y, int z);
	}

	private record Cell(int x, int y, int z) {
	}

	/** Enough for a bridge about 80 blocks long and 3 wide with its tree; the search gives up past it. */
	public static final int MAX_CELLS = 1024;

	private RootSearch() {
	}

	/** Whether the root or trunk at this position is joined, block touching block, to a trunk that still has leaves. */
	public static boolean reachesLivingTree(World world, int x, int y, int z) {
		Kind first = world.at(x, y, z);
		if (first != Kind.ROOT && first != Kind.TRUNK) {
			return false;
		}

		Set<Cell> seen = new HashSet<>();
		ArrayDeque<Cell> queue = new ArrayDeque<>();
		Cell start = new Cell(x, y, z);
		seen.add(start);
		queue.add(start);
		while (!queue.isEmpty()) {
			Cell cell = queue.poll();
			boolean trunk = world.at(cell.x, cell.y, cell.z) == Kind.TRUNK;
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						Kind kind = world.at(cell.x + dx, cell.y + dy, cell.z + dz);
						if (trunk && kind == Kind.LEAVES) {
							return true;
						}

						if (kind == Kind.ROOT || kind == Kind.TRUNK) {
							Cell next = new Cell(cell.x + dx, cell.y + dy, cell.z + dz);
							if (seen.size() < MAX_CELLS && seen.add(next)) {
								queue.add(next);
							}
						}
					}
				}
			}
		}

		return false;
	}
}
