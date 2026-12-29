package io.github.gr8monk3ys.inunison.client;

import io.github.gr8monk3ys.inunison.swarm.Glows;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

public class InUnisonClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ParticleProviderRegistry.getInstance().register(Glows.GLOW, sprites -> new GlowParticle.Provider(sprites, 1.15F, 0.8F, 14));
		ParticleProviderRegistry.getInstance().register(Glows.SPARK, sprites -> new GlowParticle.Provider(sprites, 0.07F, 1.0F, 16));
	}
}
