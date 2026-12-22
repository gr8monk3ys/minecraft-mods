package io.github.gr8monk3ys.speakingtubes.relay;

import io.github.gr8monk3ys.speakingtubes.SpeakingTubes;
import io.github.gr8monk3ys.speakingtubes.network.Loudness;
import io.github.gr8monk3ys.speakingtubes.tube.TubeBlock;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.phys.Vec3;

/** Hears vibrations and sounds at tube mouths and replays them at the other mouths of the network. */
public final class RelayFeature {
	/** How close to a mouth a vibration or sound must start, in blocks. */
	public static final int MOUTH_RADIUS = 2;
	public static final float RELAYED_VOLUME = 0.5F;
	/** The most vibrations, and the most sounds, one mouth relays in a tick: room for a chord, but a cap on noisy machines. */
	public static final int MAX_PER_TICK = 8;

	public static final GameRule<Boolean> RELAY = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC)
		.buildAndRegister(SpeakingTubes.id("relay"));
	public static final GameRule<Boolean> RELAY_WAKES_WARDENS = GameRuleBuilder.forBoolean(false).category(GameRuleCategory.MOBS)
		.buildAndRegister(SpeakingTubes.id("relay_wakes_wardens"));
	public static final GameRule<Integer> MAX_NETWORK_SIZE = GameRuleBuilder.forInteger(512).range(1, 65536).category(GameRuleCategory.MISC)
		.buildAndRegister(SpeakingTubes.id("max_network_size"));

	public static final TagKey<GameEvent> LOUD_EVENTS = TagKey.create(Registries.GAME_EVENT, SpeakingTubes.id("loud"));
	public static final TagKey<GameEvent> MUSIC_EVENTS = TagKey.create(Registries.GAME_EVENT, SpeakingTubes.id("music"));
	/** Vibrations tubes never carry, such as sculk sensors clicking, so two sensors on one tube can't ping each other forever. */
	public static final TagKey<GameEvent> IGNORED_EVENTS = TagKey.create(Registries.GAME_EVENT, SpeakingTubes.id("ignored"));

	private static final Map<ServerLevel, TickMemory> MEMORY = new WeakHashMap<>();
	private static int relaying;
	private static final List<Watcher> WATCHERS = new CopyOnWriteArrayList<>();

	private RelayFeature() {
	}

	public static void init() {
		TubeIndex.init();
	}

	/** How much each mouth has relayed this tick, for the {@link #MAX_PER_TICK} cap. */
	private static final class TickMemory {
		long tick = Long.MIN_VALUE;
		final Long2IntOpenHashMap events = new Long2IntOpenHashMap();
		final Long2IntOpenHashMap sounds = new Long2IntOpenHashMap();

		TickMemory now(long gameTime) {
			if (gameTime != this.tick) {
				this.tick = gameTime;
				this.events.clear();
				this.sounds.clear();
			}

			return this;
		}
	}

	/** Told of every vibration or sound replayed at a mouth; for tests and debugging. */
	@FunctionalInterface
	public interface Watcher {
		void relayed(ServerLevel level, BlockPos mouth, boolean sound);
	}

	public static void watch(Watcher watcher) {
		WATCHERS.add(watcher);
	}

	public static void unwatch(Watcher watcher) {
		WATCHERS.remove(watcher);
	}

	public static void onGameEvent(ServerLevel level, Holder<GameEvent> event, Vec3 position, GameEvent.Context context) {
		if (relaying > 0 || !event.is(GameEventTags.VIBRATIONS) || event.is(IGNORED_EVENTS) || !level.getGameRules().get(RELAY)) {
			return;
		}

		Entity source = context.sourceEntity();
		if (source != null && (source.isSpectator() || source.dampensVibrations()
			|| source.isSteppingCarefully() && event.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING))) {
			return;
		}

		List<BlockPos> mouths = mouthsNear(level, position);
		if (mouths.isEmpty()) {
			return;
		}

		Set<BlockPos> destinations = destinations(level, mouths, loudness(level, event, position), memory(level).events);
		if (destinations.isEmpty()) {
			return;
		}

		showEntering(level, position, mouths);
		GameEvent.Context relayed = level.getGameRules().get(RELAY_WAKES_WARDENS) ? context : new GameEvent.Context(null, context.affectedState());
		relaying++;
		try {
			for (BlockPos mouth : destinations) {
				WATCHERS.forEach(w -> w.relayed(level, mouth, false));
				level.gameEvent(event, Vec3.atCenterOf(mouth), relayed);
			}
		} finally {
			relaying--;
		}
	}

	public static void onSound(
		ServerLevel level, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed
	) {
		if (relaying > 0 || !level.getGameRules().get(RELAY)) {
			return;
		}

		Vec3 position = new Vec3(x, y, z);
		List<BlockPos> mouths = mouthsNear(level, position);
		if (mouths.isEmpty()) {
			return;
		}

		Set<BlockPos> destinations = destinations(level, mouths, loudness(sound), memory(level).sounds);
		if (destinations.isEmpty()) {
			return;
		}

		relaying++;
		try {
			for (BlockPos mouth : destinations) {
				Vec3 at = Vec3.atCenterOf(mouth);
				WATCHERS.forEach(w -> w.relayed(level, mouth, true));
				level.playSeededSound(null, at.x, at.y, at.z, sound, source, volume * RELAYED_VOLUME, pitch, seed);
			}
		} finally {
			relaying--;
		}
	}

	private static TickMemory memory(ServerLevel level) {
		return MEMORY.computeIfAbsent(level, l -> new TickMemory()).now(level.getGameTime());
	}

	private static List<BlockPos> mouthsNear(ServerLevel level, Vec3 position) {
		List<BlockPos> mouths = new ArrayList<>();
		for (BlockPos pos : TubeIndex.near(level, BlockPos.containing(position), MOUTH_RADIUS)) {
			if (level.getBlockState(pos).getBlock() instanceof TubeBlock && TubeBlock.isMouth(level.getBlockState(pos))) {
				mouths.add(pos);
			}
		}

		return mouths;
	}

	/** Every mouth the hearing mouths reach, minus the hearing mouths themselves, which heard it already. */
	private static Set<BlockPos> destinations(ServerLevel level, List<BlockPos> hearing, Loudness loudness, Long2IntOpenHashMap relayedThisTick) {
		int maxSize = level.getGameRules().get(MAX_NETWORK_SIZE);
		Set<BlockPos> destinations = new LinkedHashSet<>();
		for (BlockPos mouth : hearing) {
			// Only what the tubes really carry counts toward the cap, so a footstep that a weathered tube drops can't use up
			// the place of a bell in the same tick.
			Set<BlockPos> reachable = RouteCache.mouthsReachable(level, mouth, loudness, maxSize);
			if (!reachable.isEmpty() && relayedThisTick.addTo(mouth.asLong(), 1) < MAX_PER_TICK) {
				destinations.addAll(reachable);
			}
		}

		hearing.forEach(destinations::remove);
		return destinations;
	}

	private static void showEntering(ServerLevel level, Vec3 position, List<BlockPos> mouths) {
		for (BlockPos mouth : mouths) {
			int ticks = Math.max(1, (int) Math.round(position.distanceTo(Vec3.atCenterOf(mouth))));
			level.sendParticles(new VibrationParticleOption(new BlockPositionSource(mouth), ticks), position.x, position.y, position.z, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	static Loudness loudness(ServerLevel level, Holder<GameEvent> event, Vec3 position) {
		if (event.is(MUSIC_EVENTS)) {
			return Loudness.MUSIC;
		}

		if (event.is(LOUD_EVENTS) || event.is(GameEvent.BLOCK_CHANGE) && level.getBlockState(BlockPos.containing(position)).is(Blocks.BELL)) {
			return Loudness.LOUD;
		}

		return Loudness.QUIET;
	}

	static Loudness loudness(Holder<SoundEvent> sound) {
		Identifier id = sound.value().location();
		if (!id.getNamespace().equals("minecraft")) {
			return Loudness.QUIET;
		}

		String path = id.getPath();
		if (path.startsWith("block.note_block.")) {
			return Loudness.MUSIC;
		}

		if (path.startsWith("block.bell.") || path.equals("entity.generic.explode")) {
			return Loudness.LOUD;
		}

		return Loudness.QUIET;
	}
}
