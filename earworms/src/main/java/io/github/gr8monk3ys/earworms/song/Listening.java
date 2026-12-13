package io.github.gr8monk3ys.earworms.song;

import io.github.gr8monk3ys.earworms.EarwormsRules;
import io.github.gr8monk3ys.earworms.logic.TuneSplitter;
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

	private static final Map<AbstractVillager, Ear> EARS = new WeakHashMap<>();

	private Listening() {
	}

	/** A tunable note block played {@code note} at {@code pos}. */
	public static void noteHeard(ServerLevel level, BlockPos pos, int note) {
		if (!level.getGameRules().get(EarwormsRules.LEARNING)) {
			return;
		}

		long now = level.getGameTime();
		Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, RANGE, false);
		Optional<UUID> player = Optional.ofNullable(nearest).map(Entity::getUUID);
		for (AbstractVillager villager : level.getEntitiesOfClass(AbstractVillager.class, new AABB(pos).inflate(RANGE), LivingEntity::isAlive)) {
			Ear ear = EARS.computeIfAbsent(villager, v -> new Ear());
			Optional<UUID> writer = ear.writer;
			ear.splitter.add(note, now).ifPresent(tune -> Ears.hear(level, villager, tune, writer));
			ear.writer = player;
		}
	}

	/** Ends the tunes nobody has added to for a second. */
	public static void tick(ServerLevel level) {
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
