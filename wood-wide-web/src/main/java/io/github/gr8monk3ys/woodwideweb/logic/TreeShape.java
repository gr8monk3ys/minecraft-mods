package io.github.gr8monk3ys.woodwideweb.logic;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** What a group of logs is (design spec rules 1 and 5). Plain Java, so the unit tests run without the game. */
public final class TreeShape {
	public enum Kind { LOG, LEAVES, OTHER }

	/** Looks up what is at a position. */
	@FunctionalInterface
	public interface World {
		Kind at(int x, int y, int z);
	}

	public static final int MAX_LOGS = 256;
	public static final int MIN_LOGS = 3;
	public static final int MOTHER_LOGS = 20;

	/** The result of following the logs from one log. */
	public record Result(int logs, boolean leaves, boolean twoByTwo) {
		public boolean isTree() {
			return this.leaves && this.logs >= MIN_LOGS;
		}

		public boolean isMother() {
			return this.isTree() && (this.twoByTwo || this.logs >= MOTHER_LOGS);
		}
	}

	private TreeShape() {
	}

	public static Result follow(World world, int x, int y, int z) {
		Set<Long> seen = new HashSet<>();
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		boolean leaves = false;
		if (world.at(x, y, z) != Kind.LOG) {
			return new Result(0, false, false);
		}

		queue.add(new int[] {x, y, z});
		seen.add(key(x, y, z));
		while (!queue.isEmpty() && seen.size() <= MAX_LOGS) {
			int[] p = queue.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0) {
							continue;
						}

						int nx = p[0] + dx;
						int ny = p[1] + dy;
						int nz = p[2] + dz;
						Kind kind = world.at(nx, ny, nz);
						boolean face = Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == 1;
						if (kind == Kind.LEAVES && face) {
							leaves = true;
						} else if (kind == Kind.LOG && seen.size() <= MAX_LOGS && seen.add(key(nx, ny, nz))) {
							queue.add(new int[] {nx, ny, nz});
						}
					}
				}
			}
		}

		return new Result(Math.min(seen.size(), MAX_LOGS), leaves, twoByTwo(world, x, y, z));
	}

	/** Whether the log sits in a 2x2 square of logs at its own height, as dark oak and big spruce trunks do. */
	static boolean twoByTwo(World world, int x, int y, int z) {
		for (int sx = -1; sx <= 0; sx++) {
			for (int sz = -1; sz <= 0; sz++) {
				if (world.at(x + sx, y, z + sz) == Kind.LOG && world.at(x + sx + 1, y, z + sz) == Kind.LOG
					&& world.at(x + sx, y, z + sz + 1) == Kind.LOG && world.at(x + sx + 1, y, z + sz + 1) == Kind.LOG) {
					return true;
				}
			}
		}

		return false;
	}

	private static long key(int x, int y, int z) {
		return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
	}
}
