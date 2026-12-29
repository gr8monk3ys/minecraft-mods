package io.github.gr8monk3ys.freshpour.pour;

import io.github.gr8monk3ys.freshpour.FreshPour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;

/** The kinds of print (design spec rule 3). Who leaves which is set by entity type tags, so other mods' animals can join. */
public enum PrintKind {
	BOOTS("boots"),
	PAWS("paws"),
	HOOVES("hooves"),
	CLAWS("claws"),
	/** Pressed by hand, never walked. */
	HAND("hand");

	private final String id;
	private final TagKey<EntityType<?>> walkers;

	PrintKind(String id) {
		this.id = id;
		this.walkers = TagKey.create(Registries.ENTITY_TYPE, FreshPour.id("leaves_" + id));
	}

	public String id() {
		return this.id;
	}

	/** What {@code entity} leaves when it walks, or null for things that leave nothing. */
	public static @Nullable PrintKind of(Entity entity) {
		for (PrintKind kind : values()) {
			if (kind != HAND && BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()).is(kind.walkers)) {
				return kind;
			}
		}

		return null;
	}
}
