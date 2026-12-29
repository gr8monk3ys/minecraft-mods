package io.github.gr8monk3ys.hitchhikers.seed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gr8monk3ys.hitchhikers.Hitchhikers;
import io.github.gr8monk3ys.hitchhikers.HitchhikersRules;
import io.github.gr8monk3ys.hitchhikers.logic.Odds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Seeds in the ground, saved with their chunk until they come up (design spec rules 3 to 5). */
public final class Sowing {
	/** Ground that takes a dropped seed. Farmland, paths and mud are left out, so nobody's field fills with poppies. */
	public static final TagKey<Block> TAKES_SEEDS = TagKey.create(Registries.BLOCK, Hitchhikers.id("takes_seeds"));
	/** An area is this many blocks to each side of the seed, and a few up and down. */
	public static final int AREA = 8;
	public static final int AREA_HEIGHT = 3;

	/** A seed in the ground: where, what, and the game time it comes up. */
	public record Sown(BlockPos pos, Block plant, long up) {
		static final Codec<Sown> CODEC = RecordCodecBuilder.create(i -> i.group(
			BlockPos.CODEC.fieldOf("pos").forGetter(Sown::pos),
			BuiltInRegistries.BLOCK.byNameCodec().fieldOf("plant").forGetter(Sown::plant),
			Codec.LONG.fieldOf("up").forGetter(Sown::up)
		).apply(i, Sown::new));
	}

	public static final AttachmentType<List<Sown>> SOWN = AttachmentRegistry.create(Hitchhikers.id("sown"),
		builder -> builder.persistent(Sown.CODEC.listOf()));

	/** The loaded chunks with seeds in the ground. */
	private static final Map<ServerLevel, Set<LevelChunk>> LOADED = new WeakHashMap<>();

	private Sowing() {
	}

	public static void init() {
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
			if (chunk.hasAttached(SOWN)) {
				loaded(level).add(chunk);
			}
		});
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> loaded(level).remove(chunk));
	}

	private static Set<LevelChunk> loaded(ServerLevel level) {
		return LOADED.computeIfAbsent(level, l -> new HashSet<>());
	}

	public static List<Sown> in(LevelChunk chunk) {
		return chunk.getAttachedOrElse(SOWN, List.of());
	}

	/** Whether {@code plant} could grow at {@code pos} now: open air over ground that takes seeds. */
	public static boolean fits(ServerLevel level, BlockPos pos, Block plant) {
		BlockState state = plant.defaultBlockState();
		return level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).is(TAKES_SEEDS) && state.canSurvive(level, pos)
			&& (!(plant instanceof DoublePlantBlock) || level.getBlockState(pos.above()).isAir());
	}

	/** Plants of the clinging kinds around {@code centre}, standing or still in the ground. */
	public static int crowd(ServerLevel level, BlockPos centre) {
		int plants = 0;
		for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-AREA, -AREA_HEIGHT, -AREA), centre.offset(AREA, AREA_HEIGHT, AREA))) {
			if (level.isLoaded(pos) && level.getBlockState(pos).is(Coats.CLINGS)) {
				plants++;
			}
		}

		for (LevelChunk chunk : loaded(level)) {
			for (Sown sown : in(chunk)) {
				if (Math.abs(sown.pos().getX() - centre.getX()) <= AREA && Math.abs(sown.pos().getZ() - centre.getZ()) <= AREA
					&& Math.abs(sown.pos().getY() - centre.getY()) <= AREA_HEIGHT) {
					plants++;
				}
			}
		}

		return plants;
	}

	/** Drops a seed at {@code pos}; returns whether it took. */
	public static boolean sow(ServerLevel level, BlockPos pos, Block plant) {
		if (!fits(level, pos, plant) || crowd(level, pos) >= level.getGameRules().get(HitchhikersRules.PLANTS_PER_AREA)) {
			return false;
		}

		LevelChunk chunk = level.getChunkAt(pos);
		List<Sown> sown = new ArrayList<>(in(chunk));
		if (sown.stream().anyMatch(s -> s.pos().equals(pos))) {
			return false;
		}

		long up = level.getGameTime() + Odds.SPROUT_LEAST + level.getRandom().nextInt(Odds.SPROUT_SPREAD);
		sown.add(new Sown(pos.immutable(), plant, up));
		chunk.setAttached(SOWN, List.copyOf(sown));
		loaded(level).add(chunk);
		return true;
	}

	public static void tick(ServerLevel level) {
		if (!loaded(level).isEmpty()) {
			sprout(level, level.getGameTime());
		}
	}

	/** Brings up every seed whose time has come by {@code now}. One whose spot has been built on or trampled is lost. */
	public static void sprout(ServerLevel level, long now) {
		for (LevelChunk chunk : List.copyOf(loaded(level))) {
			List<Sown> waiting = new ArrayList<>(in(chunk));
			List<Sown> ready = waiting.stream().filter(s -> s.up() <= now && level.isLoaded(s.pos())).toList();
			if (ready.isEmpty()) {
				continue;
			}

			waiting.removeAll(ready);
			if (waiting.isEmpty()) {
				chunk.removeAttached(SOWN);
				loaded(level).remove(chunk);
			} else {
				chunk.setAttached(SOWN, List.copyOf(waiting));
			}

			for (Sown sown : ready) {
				comeUp(level, sown);
			}
		}
	}

	private static void comeUp(ServerLevel level, Sown sown) {
		if (!fits(level, sown.pos(), sown.plant())) {
			return;
		}

		BlockState state = sown.plant().defaultBlockState();
		if (sown.plant() instanceof DoublePlantBlock) {
			DoublePlantBlock.placeAt(level, state, sown.pos(), Block.UPDATE_ALL);
		} else {
			level.setBlockAndUpdate(sown.pos(), state);
		}

		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, sown.pos().getX() + 0.5, sown.pos().getY() + 0.4, sown.pos().getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.0);
	}
}
