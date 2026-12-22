package io.github.gr8monk3ys.earworms.test;

import io.github.gr8monk3ys.earworms.logic.Tune;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;

/** Note blocks played by redstone, as a player's song would be, and villagers to listen. */
final class Band {
	/** Ticks between notes of a played tune: well under the one-second gap that ends a tune. */
	static final int NOTE_TICKS = 4;
	/** Ticks between plays of the same tune: well over the gap, so each play is its own hearing. */
	static final int PLAY_TICKS = 40;

	private Band() {
	}

	static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	/** Note blocks at x = 1, 3, 5... on row z = 1, one per note of {@code tune}. */
	static void build(GameTestHelper helper, Tune tune) {
		List<Integer> notes = tune.pitches();
		for (int i = 0; i < notes.size(); i++) {
			helper.setBlock(block(i), Blocks.NOTE_BLOCK.defaultBlockState().setValue(NoteBlock.NOTE, notes.get(i)));
		}
	}

	private static BlockPos block(int i) {
		return new BlockPos(1 + 2 * i, 1, 1);
	}

	/** Plays the tune {@code times} times from {@code start}; returns the tick the last play ends on. */
	static int play(GameTestHelper helper, Tune tune, int start, int times) {
		int size = tune.pitches().size();
		for (int play = 0; play < times; play++) {
			for (int i = 0; i < size; i++) {
				int at = start + play * PLAY_TICKS + i * NOTE_TICKS;
				BlockPos power = block(i).south();
				helper.runAfterDelay(at, () -> helper.setBlock(power, Blocks.REDSTONE_BLOCK));
				helper.runAfterDelay(at + 2, () -> helper.setBlock(power, Blocks.AIR));
			}
		}

		return start + (times - 1) * PLAY_TICKS + size * NOTE_TICKS;
	}

	/** Plays the tune once by hand from {@code start}: {@code player} hits one note block after another. */
	static int playByHand(GameTestHelper helper, Tune tune, int start, Player player) {
		int size = tune.pitches().size();
		for (int i = 0; i < size; i++) {
			BlockPos pos = helper.absolutePos(block(i));
			helper.runAfterDelay(start + i * NOTE_TICKS, () -> helper.getLevel().getBlockState(pos).attack(helper.getLevel(), pos, player));
		}

		return start + size * NOTE_TICKS;
	}

	/** A villager that stays where it is put. */
	static Villager villager(GameTestHelper helper, BlockPos at) {
		Villager villager = helper.spawn(EntityTypes.VILLAGER, at);
		villager.setNoAi(true);
		return villager;
	}

	static Tune tune(Integer... notes) {
		return new Tune(List.of(notes));
	}
}
