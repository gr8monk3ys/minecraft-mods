package io.github.gr8monk3ys.hitchhikers.seed;

import com.mojang.serialization.Codec;
import io.github.gr8monk3ys.hitchhikers.Hitchhikers;
import io.github.gr8monk3ys.hitchhikers.HitchhikersRules;
import io.github.gr8monk3ys.hitchhikers.logic.Odds;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

/** The seeds in each animal's coat, saved with the animal (design spec rules 1, 2 and 6). */
public final class Coats {
	/** Animals are looked at once a second. */
	public static final int EVERY = 20;
	/** Plants whose seeds cling. */
	public static final TagKey<Block> CLINGS = TagKey.create(Registries.BLOCK, Hitchhikers.id("clings"));
	private static final TagKey<EntityType<?>> FLEECE = TagKey.create(Registries.ENTITY_TYPE, Hitchhikers.id("has_fleece"));
	private static final TagKey<EntityType<?>> COAT = TagKey.create(Registries.ENTITY_TYPE, Hitchhikers.id("has_coat"));
	/** What an animal carries, oldest first: the plants the seeds will grow into. */
	public static final AttachmentType<List<Block>> SEEDS = AttachmentRegistry.create(Hitchhikers.id("seeds"),
		builder -> builder.persistent(Codec.list(BuiltInRegistries.BLOCK.byNameCodec())));

	/** Where each animal stood a second ago. */
	private static final Map<Entity, Vec3> LAST = new WeakHashMap<>();

	private Coats() {
	}

	public static void init() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
			level instanceof ServerLevel server && !player.isSpectator() ? brush(server, player, hand, entity) : InteractionResult.PASS);
	}

	public static List<Block> seeds(Entity animal) {
		return animal.getAttachedOrElse(SEEDS, List.of());
	}

	private static void set(Entity animal, List<Block> seeds) {
		if (seeds.isEmpty()) {
			animal.removeAttached(SEEDS);
		} else {
			animal.setAttached(SEEDS, List.copyOf(seeds));
		}
	}

	private static boolean is(Entity animal, TagKey<EntityType<?>> tag) {
		return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(animal.getType()).is(tag);
	}

	/** How many seeds this animal can carry: most in a fleece, none on a chicken. */
	public static int room(Entity animal) {
		return Odds.room(is(animal, FLEECE), animal instanceof Sheep sheep && sheep.isSheared(), is(animal, COAT));
	}

	/** The plant a seed of this plant grows into. Tall grass and big ferns sow the small kind, as they do on their own. */
	static Block sows(BlockState plant) {
		if (plant.is(Blocks.TALL_GRASS)) {
			return Blocks.SHORT_GRASS;
		}

		return plant.is(Blocks.LARGE_FERN) ? Blocks.FERN : plant.getBlock();
	}

	public static void tick(ServerLevel level) {
		if (!level.getGameRules().get(HitchhikersRules.SEEDS)) {
			return;
		}

		for (Animal animal : level.getEntities(EntityTypeTest.forClass(Animal.class), a -> a.isAlive() && (is(a, FLEECE) || is(a, COAT)))) {
			Vec3 now = animal.position();
			Vec3 before = LAST.put(animal, now);
			if (before != null && before.distanceToSqr(now) >= Odds.WALKING * Odds.WALKING) {
				walked(level, animal);
			}
		}
	}

	/** One second of walking: a seed may stick, and another may fall. */
	public static void walked(ServerLevel level, Animal animal) {
		BlockState plant = level.getBlockState(animal.blockPosition());
		if (plant.is(CLINGS) && animal.getRandom().nextDouble() < Odds.STICK) {
			stick(level, animal, plant);
		} else if (!seeds(animal).isEmpty() && animal.getRandom().nextDouble() < Odds.FALL) {
			fall(level, animal);
		}
	}

	/** Puts one of {@code plant}'s seeds in the coat, if there is room. */
	public static boolean stick(ServerLevel level, Animal animal, BlockState plant) {
		List<Block> seeds = new ArrayList<>(seeds(animal));
		if (seeds.size() >= room(animal)) {
			return false;
		}

		seeds.add(sows(plant));
		set(animal, seeds);
		crumbs(level, animal, plant, 6);
		return true;
	}

	/** Drops the oldest seed where the animal stands. A seed that can't grow there stays in the coat. */
	public static boolean fall(ServerLevel level, Animal animal) {
		List<Block> seeds = new ArrayList<>(seeds(animal));
		BlockPos pos = animal.blockPosition();
		if (seeds.isEmpty() || !Sowing.sow(level, pos, seeds.getFirst())) {
			return false;
		}

		Block sown = seeds.removeFirst();
		set(animal, seeds);
		crumbs(level, animal, sown.defaultBlockState(), 3);
		return true;
	}

	private static void crumbs(ServerLevel level, Entity animal, BlockState plant, int count) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, plant), animal.getX(), animal.getY() + animal.getBbHeight() * 0.5, animal.getZ(),
			count, animal.getBbWidth() * 0.4, animal.getBbHeight() * 0.2, animal.getBbWidth() * 0.4, 0.0);
	}

	/** Brushing an animal combs every seed out as the plant's item (design spec rule 6). */
	static InteractionResult brush(ServerLevel level, Player player, InteractionHand hand, Entity entity) {
		ItemStack stack = player.getItemInHand(hand);
		List<Block> seeds = seeds(entity);
		if (!stack.is(Items.BRUSH) || seeds.isEmpty()) {
			return InteractionResult.PASS;
		}

		for (Block plant : seeds) {
			entity.spawnAtLocation(level, new ItemStack(plant));
		}

		set(entity, List.of());
		stack.hurtAndBreak(1, player, hand);
		level.playSound(null, entity, SoundEvents.BRUSH_GENERIC, SoundSource.NEUTRAL, 1.0F, 1.0F);
		return InteractionResult.SUCCESS_SERVER;
	}
}
