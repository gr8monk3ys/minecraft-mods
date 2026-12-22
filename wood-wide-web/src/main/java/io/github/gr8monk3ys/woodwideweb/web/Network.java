package io.github.gr8monk3ys.woodwideweb.web;

import io.github.gr8monk3ys.woodwideweb.WoodWideWebRules;
import io.github.gr8monk3ys.woodwideweb.logic.Reach;
import io.github.gr8monk3ys.woodwideweb.logic.TreeShape;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Finds networked trees, the saplings they reach and the networks they form (design spec rules 1 to 3). */
public final class Network {
	/** A networked tree, by its bottom log. */
	public record Tree(BlockPos root, boolean mother) {
	}

	/** What a sapling draws from: whether any networked tree reaches it, and whether one of them is a mother tree. */
	public record Link(boolean linked, boolean mother) {
		public static final Link NONE = new Link(false, false);
	}

	private Network() {
	}

	public static int radius(ServerLevel level) {
		return level.getGameRules().get(WoodWideWebRules.LINK_RADIUS);
	}

	public static boolean active(ServerLevel level) {
		return level.getGameRules().get(WoodWideWebRules.NETWORK);
	}

	public static boolean isMushroom(BlockState state) {
		return state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM);
	}

	static TreeShape.World shapes(Level level) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		return (x, y, z) -> {
			pos.set(x, y, z);
			if (!level.isLoaded(pos)) {
				return TreeShape.Kind.OTHER;
			}

			BlockState state = level.getBlockState(pos);
			if (state.is(BlockTags.LOGS)) {
				return TreeShape.Kind.LOG;
			}

			return state.is(BlockTags.LEAVES) ? TreeShape.Kind.LEAVES : TreeShape.Kind.OTHER;
		};
	}

	/** The networked tree whose bottom log is at {@code root}, if it is one: a log on soil (dirt, podzol, moss, mud and the like), a mushroom beside it, and leaves. */
	public static @Nullable Tree treeAt(Level level, BlockPos root) {
		if (!level.getBlockState(root).is(BlockTags.LOGS) || !level.getBlockState(root.below()).is(BlockTags.SUBSTRATE_OVERWORLD)) {
			return null;
		}

		boolean mushroom = false;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			mushroom |= isMushroom(level.getBlockState(root.relative(side)));
		}

		if (!mushroom) {
			return null;
		}

		TreeShape.Result shape = TreeShape.follow(shapes(level), root.getX(), root.getY(), root.getZ());
		return shape.isTree() ? new Tree(root.immutable(), shape.isMother()) : null;
	}

	/** The networked trees whose bottom logs are within {@code radius} of {@code centre}, found by their mushrooms. */
	public static List<Tree> treesNear(ServerLevel level, BlockPos centre, int radius) {
		Map<BlockPos, Tree> trees = new LinkedHashMap<>();
		int[] c = {centre.getX(), centre.getY(), centre.getZ()};
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// A mushroom beside a root can stand one block further out than the root itself.
		int reach = radius + 1;
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				pos.set(centre.getX() + dx, centre.getY(), centre.getZ() + dz);
				if (!level.isLoaded(pos)) {
					continue;
				}

				for (int dy = -Reach.MAX_HEIGHT; dy <= Reach.MAX_HEIGHT; dy++) {
					pos.setY(centre.getY() + dy);
					if (!isMushroom(level.getBlockState(pos))) {
						continue;
					}

					for (Direction side : Direction.Plane.HORIZONTAL) {
						BlockPos root = pos.relative(side);
						if (trees.containsKey(root) || !Reach.within(c, new int[] {root.getX(), root.getY(), root.getZ()}, radius)) {
							continue;
						}

						Tree tree = treeAt(level, root);
						if (tree != null) {
							trees.put(tree.root(), tree);
						}
					}
				}
			}
		}

		return new ArrayList<>(trees.values());
	}

	/** Every networked tree linked to these, link by link (design spec rule 3), at most Reach.MAX_TREES. */
	public static List<Tree> network(ServerLevel level, List<Tree> start, int radius) {
		Map<BlockPos, Tree> found = new LinkedHashMap<>();
		ArrayDeque<Tree> queue = new ArrayDeque<>();
		for (Tree tree : start) {
			if (found.size() < Reach.MAX_TREES && found.putIfAbsent(tree.root(), tree) == null) {
				queue.add(tree);
			}
		}

		while (!queue.isEmpty() && found.size() < Reach.MAX_TREES) {
			for (Tree next : treesNear(level, queue.poll().root(), radius)) {
				if (found.size() < Reach.MAX_TREES && found.putIfAbsent(next.root(), next) == null) {
					queue.add(next);
				}
			}
		}

		return new ArrayList<>(found.values());
	}

	public static Link linkFor(ServerLevel level, BlockPos sapling) {
		List<Tree> trees = treesNear(level, sapling, radius(level));
		return new Link(!trees.isEmpty(), trees.stream().anyMatch(Tree::mother));
	}

	/** Saplings within {@code radius} of a tree's root. */
	public static List<BlockPos> saplingsNear(ServerLevel level, BlockPos root, int radius) {
		List<BlockPos> saplings = new ArrayList<>();
		int[] c = {root.getX(), root.getY(), root.getZ()};
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				pos.set(root.getX() + dx, root.getY(), root.getZ() + dz);
				if (!level.isLoaded(pos)) {
					continue;
				}

				for (int dy = -Reach.MAX_HEIGHT; dy <= Reach.MAX_HEIGHT; dy++) {
					pos.setY(root.getY() + dy);
					if (level.getBlockState(pos).getBlock() instanceof SaplingBlock && Reach.within(c, new int[] {pos.getX(), pos.getY(), pos.getZ()}, radius)) {
						saplings.add(pos.immutable());
					}
				}
			}
		}

		return saplings;
	}
}
