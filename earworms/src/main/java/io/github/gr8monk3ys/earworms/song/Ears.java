package io.github.gr8monk3ys.earworms.song;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gr8monk3ys.earworms.Earworms;
import io.github.gr8monk3ys.earworms.EarwormsRules;
import io.github.gr8monk3ys.earworms.logic.Discount;
import io.github.gr8monk3ys.earworms.logic.Known;
import io.github.gr8monk3ys.earworms.logic.Memory;
import io.github.gr8monk3ys.earworms.logic.Tune;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;

/** What each villager remembers, saved with the villager and kept through zombie conversion and curing. */
public final class Ears {
	public static final Codec<Tune> TUNE_CODEC = Codec.intRange(0, 24).listOf(1, Tune.MAX_NOTES).xmap(Tune::new, Tune::pitches);
	private static final Codec<Known> KNOWN_CODEC = RecordCodecBuilder.create(i -> i.group(
		TUNE_CODEC.fieldOf("notes").forGetter(Known::tune),
		UUIDUtil.CODEC.optionalFieldOf("writer").forGetter(Known::writer)
	).apply(i, Known::new));
	/** A tune heard but not learned yet, and how many times. */
	public record Heard(Tune tune, int times) {
		static final Codec<Heard> CODEC = RecordCodecBuilder.create(i -> i.group(
			TUNE_CODEC.fieldOf("notes").forGetter(Heard::tune),
			Codec.intRange(1, Memory.LEARN_AFTER).fieldOf("times").forGetter(Heard::times)
		).apply(i, Heard::new));
	}

	/** The saved form: tunes known, and tunes heard but not learned yet with how often. */
	public record Saved(List<Known> known, List<Heard> heard) {
		public static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
			KNOWN_CODEC.listOf().optionalFieldOf("known", List.of()).forGetter(Saved::known),
			Heard.CODEC.listOf().optionalFieldOf("heard", List.of()).forGetter(Saved::heard)
		).apply(i, Saved::new));

		static Saved of(Memory memory) {
			return new Saved(memory.knownTunes(), memory.heard().entrySet().stream().map(e -> new Heard(e.getKey(), e.getValue())).toList());
		}

		Memory memory() {
			Map<Tune, Integer> times = new LinkedHashMap<>();
			this.heard.forEach(h -> times.put(h.tune(), h.times()));
			return new Memory(this.known, times);
		}
	}

	public static final AttachmentType<Saved> MEMORY = AttachmentRegistry.create(Earworms.id("memory"),
		builder -> builder.persistent(Saved.CODEC).copyOnDeath());

	private Ears() {
	}

	public static void init() {
	}

	/** A copy of what {@code entity} remembers; change it and {@link #set} it back. */
	public static Memory memory(Entity entity) {
		Saved saved = entity.getAttached(MEMORY);
		return saved == null ? new Memory() : saved.memory();
	}

	public static void set(Entity entity, Memory memory) {
		if (memory.isEmpty()) {
			entity.removeAttached(MEMORY);
		} else {
			entity.setAttached(MEMORY, Saved.of(memory));
		}
	}

	public static List<Known> known(Entity entity) {
		Saved saved = entity.getAttached(MEMORY);
		return saved == null ? List.of() : saved.known();
	}

	/** Spec rule 2: one more hearing of {@code tune}. A villager that learns it shows it and hums it soon. */
	public static void hear(ServerLevel level, Entity listener, Tune tune, Optional<UUID> writer) {
		if (!level.getGameRules().get(EarwormsRules.LEARNING)) {
			return;
		}

		Memory memory = memory(listener);
		boolean learned = memory.hear(tune, writer);
		set(listener, memory);
		if (learned) {
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, listener.getX(), listener.getEyeY() + 0.3, listener.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
			Humming.soon(listener, level.getGameTime());
		}
	}

	/** Spec rule 6: called while vanilla works out a villager's prices for {@code player}. */
	public static void applyDiscount(Villager villager, Player player) {
		if (!(villager.level() instanceof ServerLevel level)) {
			return;
		}

		int percent = level.getGameRules().get(EarwormsRules.DISCOUNT_PERCENT);
		if (percent <= 0 || !villager.hasAttached(MEMORY) || !memory(villager).knowsTuneBy(player.getUUID())) {
			return;
		}

		for (MerchantOffer offer : villager.getOffers()) {
			int off = Discount.amount(offer.getBaseCostA().getCount(), percent);
			if (off > 0) {
				offer.addToSpecialPriceDiff(-off);
			}
		}
	}
}
