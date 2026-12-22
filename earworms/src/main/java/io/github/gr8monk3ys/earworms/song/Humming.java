package io.github.gr8monk3ys.earworms.song;

import io.github.gr8monk3ys.earworms.EarwormsRules;
import io.github.gr8monk3ys.earworms.logic.Known;
import io.github.gr8monk3ys.earworms.logic.Tune;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.entity.EntityTypeTest;

/**
 * Spec rules 3 to 5: villagers who know a tune hum it now and then, and the villagers and wandering traders who hear
 * the hum count it as a hearing. That is how a tune spreads through a village and, with a trader, to the next one.
 */
public final class Humming {
	/** Ticks between hummed notes. */
	public static final int NOTE_TICKS = 5;
	/** How far a hum carries. */
	public static final double RANGE = 8.0;

	private static final class Hum {
		final Known song;
		int index;
		long next;

		Hum(Known song, long next) {
			this.song = song;
			this.next = next;
		}
	}

	private static final Map<Entity, Hum> HUMS = new WeakHashMap<>();
	private static final Map<Entity, Long> NEXT = new WeakHashMap<>();

	private Humming() {
	}

	/** Starts {@code villager} humming {@code song} now; returns how many ticks the hum lasts. */
	public static int start(AbstractVillager villager, Known song) {
		HUMS.put(villager, new Hum(song, villager.level().getGameTime()));
		return song.tune().pitches().size() * NOTE_TICKS;
	}

	public static boolean isHumming(Entity villager) {
		return HUMS.containsKey(villager);
	}

	/** Brings the next hum forward, for a villager who just learned a tune. */
	public static void soon(Entity villager, long now) {
		NEXT.put(villager, now + 40 + villager.getRandom().nextInt(100));
	}

	public static void tick(ServerLevel level) {
		long now = level.getGameTime();
		playHums(level, now);
		if (now % 20 == 0) {
			startHums(level, now);
		}
	}

	private static void playHums(ServerLevel level, long now) {
		if (HUMS.isEmpty()) {
			return;
		}

		List<Map.Entry<Entity, Hum>> finished = new ArrayList<>();
		Iterator<Map.Entry<Entity, Hum>> it = HUMS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Entity, Hum> entry = it.next();
			Entity villager = entry.getKey();
			if (villager.isRemoved()) {
				it.remove();
				continue;
			}

			Hum hum = entry.getValue();
			if (villager.level() != level || now < hum.next) {
				continue;
			}

			List<Integer> notes = hum.song.tune().pitches();
			int note = notes.get(hum.index);
			level.playSound(null, villager.getX(), villager.getEyeY(), villager.getZ(), voice(villager), SoundSource.NEUTRAL, 0.6F, Tune.pitchOf(note));
			// With a count of 0 the first offset is the note particle's colour, as a note block sends it.
			level.sendParticles(ParticleTypes.NOTE, villager.getX(), villager.getEyeY() + 0.6, villager.getZ(), 0, note / 24.0, 0.0, 0.0, 1.0);
			hum.index++;
			hum.next = now + NOTE_TICKS;
			if (hum.index >= notes.size()) {
				it.remove();
				finished.add(entry);
			}
		}

		// Listeners count a hum once it has ended.
		for (Map.Entry<Entity, Hum> entry : finished) {
			Entity hummer = entry.getKey();
			Known song = entry.getValue().song;
			for (AbstractVillager listener : level.getEntitiesOfClass(AbstractVillager.class, hummer.getBoundingBox().inflate(RANGE),
				other -> other != hummer && other.isAlive())) {
				Ears.hear(level, listener, song.tune(), song.writer());
			}
		}
	}

	private static void startHums(ServerLevel level, long now) {
		int cooldown = level.getGameRules().get(EarwormsRules.HUM_COOLDOWN);
		for (AbstractVillager villager : level.getEntities(EntityTypeTest.forClass(AbstractVillager.class), v -> v.hasAttached(Ears.MEMORY))) {
			List<Known> known = Ears.known(villager);
			if (known.isEmpty() || HUMS.containsKey(villager) || !villager.isAlive() || villager.isSleeping() || isTrading(villager)) {
				continue;
			}

			long next = NEXT.computeIfAbsent(villager, v -> now + v.getRandom().nextInt(cooldown));
			if (now >= next) {
				start(villager, known.get(villager.getRandom().nextInt(known.size())));
				NEXT.put(villager, now + cooldown + villager.getRandom().nextInt(cooldown / 2 + 1));
			}
		}
	}

	private static boolean isTrading(LivingEntity villager) {
		return villager instanceof AbstractVillager merchant && merchant.getTradingPlayer() != null;
	}

	private static SoundEvent voice(Entity villager) {
		return villager instanceof WanderingTrader ? SoundEvents.WANDERING_TRADER_AMBIENT : SoundEvents.VILLAGER_AMBIENT;
	}
}
