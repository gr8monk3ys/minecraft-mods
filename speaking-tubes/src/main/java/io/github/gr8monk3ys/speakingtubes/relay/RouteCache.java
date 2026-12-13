package io.github.gr8monk3ys.speakingtubes.relay;

import io.github.gr8monk3ys.speakingtubes.network.Loudness;
import io.github.gr8monk3ys.speakingtubes.network.TubeSearch;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Remembers which mouths each mouth reaches, until any tube anywhere is placed, removed, changes age or connections,
 * or loads or unloads. A busy doorbell then costs one map lookup per relay instead of a search.
 */
public final class RouteCache {
	private static final Map<ServerLevel, Map<Key, Set<BlockPos>>> ROUTES = new WeakHashMap<>();
	private static final Map<ServerLevel, Long> BUILT_AT = new WeakHashMap<>();
	private static long revision;

	private record Key(long mouth, Loudness loudness, int maxSize) {
	}

	private RouteCache() {
	}

	/** Called whenever a tube changes in any way that could change a route. */
	public static void invalidate() {
		revision++;
	}

	static Set<BlockPos> mouthsReachable(ServerLevel level, BlockPos mouth, Loudness loudness, int maxSize) {
		if (BUILT_AT.getOrDefault(level, -1L) != revision) {
			ROUTES.remove(level);
			BUILT_AT.put(level, revision);
		}

		return ROUTES.computeIfAbsent(level, l -> new HashMap<>()).computeIfAbsent(
			new Key(mouth.asLong(), loudness, maxSize),
			key -> Set.copyOf(TubeSearch.mouthsReachable(new LevelTubeView(level), mouth, loudness, maxSize).mouths().keySet())
		);
	}
}
