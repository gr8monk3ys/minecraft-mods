package io.github.gr8monk3ys.earworms.song;

import io.github.gr8monk3ys.earworms.EarwormsRules;
import io.github.gr8monk3ys.earworms.logic.TuneSplitter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** Spec rule 1: villagers within 16 blocks of a note block group the notes they hear into tunes. */
public final class Listening {
	public static final double RANGE = 16.0;

	/** One villager's tune in progress. Not saved: a tune cut by a restart just doesn't count. */
	private static final class Ear {
		final TuneSplitter splitter = new TuneSplitter();
		Optional<UUID> writer = Optional.empty();
	}

	/** Whose hand played a note block, kept until the block sounds, which is at most a tick later. */
	private record Hand(UUID player, long time) {
	}

	private static final Map<AbstractVillager, Ear> EARS = new WeakHashMap<>();
	private static final Map<ServerLevel, Map<BlockPos, Hand>> HANDS = new WeakHashMap<>();

	private Listening() {
	}

	/** {@code player} hit or tuned the note block at {@code pos}, and it is about to sound. */
	public static void playedByHand(ServerLevel level, BlockPos pos, Player player) {
		HANDS.computeIfAbsent(level, l -> new HashMap<>()).put(pos.immutable(), new Hand(player.getUUID(), level.getGameTime()));
	}

	/** Whoever played the note by hand, or else the nearest player, who most likely built the redstone. */
	private static Optional<UUID> player(ServerLevel level, BlockPos pos) {
		Hand hand = HANDS.getOrDefault(level, Map.of()).get(pos);
		if (hand != null) {
			return Optional.of(hand.player());
		}

		return Optional.ofNullable(level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, RANGE, false)).map(Entity::getUUID);
	}

	/** A tunable note block played {@code note} at {@code pos}. */
	public static void noteHeard(ServerLevel level, BlockPos pos, int note) {
		if (!level.getGameRules().get(EarwormsRules.LEARNING)) {
			return;
		}

		long now = level.getGameTime();
		Optional<UUID> player = player(level, pos);
		for (AbstractVillager villager : level.getEntitiesOfClass(AbstractVillager.class, new AABB(pos).inflate(RANGE), LivingEntity::isAlive)) {
			Ear ear = EARS.computeIfAbsent(villager, v -> new Ear());
			Optional<UUID> writer = ear.writer;
			ear.splitter.add(note, now).ifPresent(tune -> Ears.hear(level, villager, tune, writer));
			ear.writer = player;
		}
	}

	/** Ends the tunes nobody has added to for a second. */
	public static void tick(ServerLevel level) {
		Map<BlockPos, Hand> hands = HANDS.get(level);
		if (hands != null) {
			hands.values().removeIf(hand -> level.getGameTime() - hand.time() > 1);
		}

		if (EARS.isEmpty()) {
			return;
		}

		long now = level.getGameTime();
		Iterator<Map.Entry<AbstractVillager, Ear>> it = EARS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<AbstractVillager, Ear> entry = it.next();
			AbstractVillager villager = entry.getKey();
			if (villager.isRemoved()) {
				it.remove();
				continue;
			}

			if (villager.level() != level) {
				continue;
			}

			Ear ear = entry.getValue();
			ear.splitter.flush(now).ifPresent(tune -> Ears.hear(level, villager, tune, ear.writer));
			if (ear.splitter.isEmpty()) {
				it.remove();
			}
		}
	}
}
