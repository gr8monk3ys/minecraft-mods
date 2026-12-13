package io.github.gr8monk3ys.speakingtubes.relay;

import io.github.gr8monk3ys.speakingtubes.tube.TubeBlockEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Where the loaded tubes are, per level and chunk, so a sound or vibration can ask in a few map lookups whether any
 * tube is near it. Fed by the tubes' block entities as they load and unload.
 */
public final class TubeIndex {
	private static final Map<ServerLevel, Long2ObjectOpenHashMap<LongSet>> TUBES = new WeakHashMap<>();

	private TubeIndex() {
	}

	public static void init() {
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof TubeBlockEntity) {
				add(level, blockEntity.getBlockPos());
			}
		});
		ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof TubeBlockEntity) {
				remove(level, blockEntity.getBlockPos());
			}
		});
	}

	static void add(ServerLevel level, BlockPos pos) {
		RouteCache.invalidate();
		TUBES.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>())
			.computeIfAbsent(chunkKey(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())), c -> new LongOpenHashSet())
			.add(pos.asLong());
	}

	static void remove(ServerLevel level, BlockPos pos) {
		RouteCache.invalidate();
		Long2ObjectOpenHashMap<LongSet> chunks = TUBES.get(level);
		if (chunks == null) {
			return;
		}

		long chunk = chunkKey(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
		LongSet tubes = chunks.get(chunk);
		if (tubes != null && tubes.remove(pos.asLong()) && tubes.isEmpty()) {
			chunks.remove(chunk);
		}
	}

	private static long chunkKey(int chunkX, int chunkZ) {
		return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
	}

	/** Tube positions within {@code radius} blocks (by block distance, as vanilla game event listeners use). */
	public static List<BlockPos> near(ServerLevel level, BlockPos center, int radius) {
		Long2ObjectOpenHashMap<LongSet> chunks = TUBES.get(level);
		if (chunks == null || chunks.isEmpty()) {
			return List.of();
		}

		List<BlockPos> found = null;
		int minX = SectionPos.blockToSectionCoord(center.getX() - radius);
		int maxX = SectionPos.blockToSectionCoord(center.getX() + radius);
		int minZ = SectionPos.blockToSectionCoord(center.getZ() - radius);
		int maxZ = SectionPos.blockToSectionCoord(center.getZ() + radius);
		long radiusSqr = (long) radius * radius;
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				LongSet tubes = chunks.get(chunkKey(x, z));
				if (tubes == null) {
					continue;
				}

				for (long packed : tubes) {
					BlockPos pos = BlockPos.of(packed);
					if (pos.distSqr(center) <= radiusSqr) {
						if (found == null) {
							found = new ArrayList<>();
						}

						found.add(pos);
					}
				}
			}
		}

		return found == null ? List.of() : found;
	}
}
