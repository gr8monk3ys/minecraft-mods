package io.github.gr8monk3ys.inunison.swarm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gr8monk3ys.inunison.InUnison;
import io.github.gr8monk3ys.inunison.logic.Rhythm;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;

/** Where the firefly bushes are, and the beat each one keeps (design spec rules 1 and 5). */
public final class Bushes {
	/** One bush's beat, saved with its chunk once it has moved from the one it started on. */
	private record Beat(BlockPos pos, double beat) {
		static final Codec<Beat> CODEC = RecordCodecBuilder.create(i -> i.group(
			BlockPos.CODEC.fieldOf("pos").forGetter(Beat::pos),
			Codec.doubleRange(0.0, Rhythm.PERIOD).fieldOf("beat").forGetter(Beat::beat)
		).apply(i, Beat::new));
	}

	private static final AttachmentType<List<Beat>> BEATS = AttachmentRegistry.create(InUnison.id("beats"),
		builder -> builder.persistent(Beat.CODEC.listOf()));
	/**
	 * A point of interest on every firefly bush, the way vanilla keeps track of beds and bells, so bushes are found
	 * without searching the world, in chunks made before the mod was added too.
	 */
	private static final ResourceKey<PoiType> BUSH = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, InUnison.id("firefly_bush"));

	private Bushes() {
	}

	public static void init() {
		PoiTypes.register(BUSH, Set.copyOf(Blocks.FIREFLY_BUSH.getStateDefinition().getPossibleStates()), 0, 1);
	}

	/** Every bush within {@code reach} blocks of {@code centre} on the ground, in loaded chunks. */
	public static List<BlockPos> near(ServerLevel level, BlockPos centre, int reach) {
		return level.getPoiManager().getInSquare(type -> type.is(BUSH), centre, reach, PoiManager.Occupancy.ANY)
			.map(record -> record.getPos()).filter(pos -> level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.FIREFLY_BUSH))
			.map(BlockPos::immutable).toList();
	}

	public static double beat(ServerLevel level, BlockPos pos) {
		for (Beat beat : level.getChunkAt(pos).getAttachedOrElse(BEATS, List.of())) {
			if (beat.pos().equals(pos)) {
				return beat.beat();
			}
		}

		return Rhythm.first(pos.getX(), pos.getY(), pos.getZ());
	}

	/** Keeps a bush's new beat, and forgets bushes in the same chunk that are gone. */
	public static void keep(ServerLevel level, BlockPos pos, double beat) {
		LevelChunk chunk = level.getChunkAt(pos);
		List<Beat> beats = new ArrayList<>(chunk.getAttachedOrElse(BEATS, List.of()));
		beats.removeIf(b -> b.pos().equals(pos) || !level.getBlockState(b.pos()).is(Blocks.FIREFLY_BUSH));
		beats.add(new Beat(pos.immutable(), beat));
		chunk.setAttached(BEATS, List.copyOf(beats));
	}
}
