package io.github.gr8monk3ys.inunison.swarm;

import io.github.gr8monk3ys.inunison.InUnison;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;

/** What a flash looks like: a soft glow over the bush and a few bright fireflies in it, both lit in the darkest night. */
public final class Glows {
	public static final SimpleParticleType GLOW = Registry.register(BuiltInRegistries.PARTICLE_TYPE, InUnison.id("glow"), FabricParticleTypes.simple());
	public static final SimpleParticleType SPARK = Registry.register(BuiltInRegistries.PARTICLE_TYPE, InUnison.id("spark"), FabricParticleTypes.simple());

	private Glows() {
	}

	public static void init() {
	}

	/** Seen from as far as the bushes are awake, so a bank across the water flashes too. */
	static void flash(ServerLevel level, BlockPos pos) {
		level.sendParticles(GLOW, true, false, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
		level.sendParticles(SPARK, true, false, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 7, 0.3, 0.25, 0.3, 0.0);
	}
}
