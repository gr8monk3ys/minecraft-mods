package io.github.gr8monk3ys.freshpour.pour;

import io.github.gr8monk3ys.freshpour.FreshPourRules;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

/**
 * Which concrete is still wet (design spec rule 1). Kept in memory only: concrete that was wet when the world closed has
 * dried by the time it opens again.
 */
public final class WetConcrete {
	/** The block the powder became, so a mark left where nothing was placed after all counts for nothing. */
	private record Pour(Block concrete, long dries) {
	}

	private static final Map<ServerLevel, Map<BlockPos, Pour>> POURS = new WeakHashMap<>();

	private WetConcrete() {
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(WetConcrete::tick);
	}

	/** Concrete powder at {@code pos} has just turned into {@code concrete}, or is about to this tick. */
	public static void pour(ServerLevel level, BlockPos pos, Block concrete) {
		int seconds = level.getGameRules().get(FreshPourRules.WET_SECONDS);
		if (seconds > 0) {
			POURS.computeIfAbsent(level, l -> new HashMap<>()).put(pos.immutable(), new Pour(concrete, level.getGameTime() + seconds * 20L));
		}
	}

	public static boolean isWet(ServerLevel level, BlockPos pos) {
		Pour pour = POURS.getOrDefault(level, Map.of()).get(pos);
		return pour != null && level.getGameTime() < pour.dries() && level.getBlockState(pos).is(pour.concrete());
	}

	private static void tick(ServerLevel level) {
		Map<BlockPos, Pour> pours = POURS.get(level);
		if (pours == null || pours.isEmpty() || level.getGameTime() % 10 != 0) {
			return;
		}

		Iterator<Map.Entry<BlockPos, Pour>> it = pours.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Pour> entry = it.next();
			BlockPos pos = entry.getKey();
			if (!level.isLoaded(pos) || level.getGameTime() >= entry.getValue().dries() || !level.getBlockState(pos).is(entry.getValue().concrete())) {
				it.remove();
			} else if (level.getRandom().nextInt(6) == 0 && level.getBlockState(pos.above()).isAir()) {
				// A glint of water now and then shows that it is still wet.
				level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 1, 0.3, 0.0, 0.3, 0.0);
			}
		}
	}
}
