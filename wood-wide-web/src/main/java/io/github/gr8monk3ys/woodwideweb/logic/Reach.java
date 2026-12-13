package io.github.gr8monk3ys.woodwideweb.logic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Who links to whom (design spec rule 3). Positions are {x, y, z} triples. */
public final class Reach {
	public static final int MAX_HEIGHT = 6;
	public static final int MAX_TREES = 32;

	private Reach() {
	}

	public static boolean within(int[] a, int[] b, int radius) {
		long dx = a[0] - b[0];
		long dz = a[2] - b[2];
		return Math.abs(a[1] - b[1]) <= MAX_HEIGHT && dx * dx + dz * dz <= (long) radius * radius;
	}

	/** Every tree in {@code trees} reachable from {@code start} link by link, start included, at most MAX_TREES. */
	public static List<int[]> network(List<int[]> trees, int start, int radius) {
		List<int[]> found = new ArrayList<>();
		boolean[] seen = new boolean[trees.size()];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		queue.add(start);
		seen[start] = true;
		while (!queue.isEmpty() && found.size() < MAX_TREES) {
			int i = queue.poll();
			found.add(trees.get(i));
			for (int j = 0; j < trees.size(); j++) {
				if (!seen[j] && within(trees.get(i), trees.get(j), radius)) {
					seen[j] = true;
					queue.add(j);
				}
			}
		}

		return found;
	}
}
