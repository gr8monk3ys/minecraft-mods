package io.github.gr8monk3ys.stalacpipe.stone;

import io.github.gr8monk3ys.stalacpipe.Stalacpipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Finds hanging and standing speleothems: pointed dripstone, sulfur spikes and icicles (design spec rule 1). */
public final class Stones {
	/** Stones that ring with a small, high bell instead of stone: icicles. */
	public static final TagKey<Block> RINGS_LIKE_ICE = TagKey.create(Registries.BLOCK, Stalacpipe.id("rings_like_ice"));
	/** Far past anything a cave grows; keeps a silly tower of dripstone cheap. */
	private static final int MOST = 64;

	/** A hanging stone, by the block that holds on to the ceiling. */
	public record Hanging(BlockPos root, int length, boolean ice) {
		public BlockPos tip() {
			return this.root.below(this.length - 1);
		}
	}

	private Stones() {
	}

	private static boolean points(BlockState state, Direction way) {
		return state.getBlock() instanceof SpeleothemBlock && state.getValue(SpeleothemBlock.TIP_DIRECTION) == way;
	}

	public static boolean isStanding(BlockState state) {
		return points(state, Direction.UP);
	}

	/** The hanging stone that the block at {@code pos} is part of, if it is part of one. */
	public static @Nullable Hanging at(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!points(state, Direction.DOWN)) {
			return null;
		}

		Block stone = state.getBlock();
		BlockPos root = pos;
		for (int i = 0; i < MOST && same(level, root.above(), stone); i++) {
			root = root.above();
		}

		int length = 1;
		while (length < MOST && same(level, root.below(length), stone)) {
			length++;
		}

		return new Hanging(root.immutable(), length, state.is(RINGS_LIKE_ICE));
	}

	private static boolean same(Level level, BlockPos pos, Block stone) {
		BlockState state = level.getBlockState(pos);
		return state.is(stone) && points(state, Direction.DOWN);
	}
}
