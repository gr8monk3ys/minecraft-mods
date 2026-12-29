package io.github.gr8monk3ys.stalacpipe.stone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gr8monk3ys.stalacpipe.Stalacpipe;
import io.github.gr8monk3ys.stalacpipe.logic.Pitch;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/** Which stones have been tuned, and how. Saved with the chunk each stone hangs in (design spec rules 2 and 6). */
public final class Tunings {
	/** One tuned stone: the block it hangs by and how many times it was shaved past its first tuning. */
	public record Tuned(BlockPos root, int shave) {
		static final Codec<Tuned> CODEC = RecordCodecBuilder.create(i -> i.group(
			BlockPos.CODEC.fieldOf("root").forGetter(Tuned::root),
			Codec.intRange(0, Pitch.SHAVES - 1).fieldOf("shave").forGetter(Tuned::shave)
		).apply(i, Tuned::new));
	}

	public static final AttachmentType<List<Tuned>> TUNED = AttachmentRegistry.create(Stalacpipe.id("tuned"),
		builder -> builder.persistent(Tuned.CODEC.listOf()));

	/** The loaded chunks that hold tuned stones, so the drips never search the world for them. */
	private static final Map<ServerLevel, Set<LevelChunk>> LOADED = new WeakHashMap<>();

	private Tunings() {
	}

	public static void init() {
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
			if (chunk.hasAttached(TUNED)) {
				loaded(level).add(chunk);
			}
		});
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> loaded(level).remove(chunk));
	}

	static Set<LevelChunk> loaded(ServerLevel level) {
		return LOADED.computeIfAbsent(level, l -> new HashSet<>());
	}

	static List<Tuned> in(LevelChunk chunk) {
		return chunk.getAttachedOrElse(TUNED, List.of());
	}

	/** How the stone hanging at {@code root} was tuned, or empty if it never was. */
	public static OptionalInt shave(ServerLevel level, BlockPos root) {
		for (Tuned tuned : in(level.getChunkAt(root))) {
			if (tuned.root().equals(root)) {
				return OptionalInt.of(tuned.shave());
			}
		}

		return OptionalInt.empty();
	}

	public static void tune(ServerLevel level, BlockPos root, int shave) {
		LevelChunk chunk = level.getChunkAt(root);
		List<Tuned> tuned = new ArrayList<>(in(chunk));
		tuned.removeIf(t -> t.root().equals(root));
		tuned.add(new Tuned(root.immutable(), shave));
		chunk.setAttached(TUNED, List.copyOf(tuned));
		loaded(level).add(chunk);
	}

	/** Forgets a stone that is gone. */
	public static void forget(ServerLevel level, BlockPos root) {
		LevelChunk chunk = level.getChunkAt(root);
		List<Tuned> tuned = new ArrayList<>(in(chunk));
		if (!tuned.removeIf(t -> t.root().equals(root))) {
			return;
		}

		if (tuned.isEmpty()) {
			chunk.removeAttached(TUNED);
			loaded(level).remove(chunk);
		} else {
			chunk.setAttached(TUNED, List.copyOf(tuned));
		}
	}
}
