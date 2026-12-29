package io.github.gr8monk3ys.inunison.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** A light that swells and fades where it is, at full brightness however dark it is around it. */
public final class GlowParticle extends SingleQuadParticle {
	/** The light level pair the game uses for things that shine by themselves. */
	private static final int FULL_BRIGHT = 0xF000F0;
	private final float size;
	private final float strength;

	private GlowParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, float size, float strength, int lifetime) {
		super(level, x, y, z, sprite);
		this.size = size;
		this.strength = strength;
		this.lifetime = lifetime;
		this.gravity = 0.0F;
		this.hasPhysics = false;
		this.quadSize = size;
		this.alpha = 0.0F;
	}

	@Override
	public void tick() {
		super.tick();
		this.alpha = this.strength * this.swell(0.0F);
	}

	/** 0 at the start and the end, 1 a third of the way through: quick to light, slower to go out. */
	private float swell(float partial) {
		float part = Math.min(1.0F, (this.age + partial) / this.lifetime);
		return part < 0.3F ? part / 0.3F : (1.0F - part) / 0.7F;
	}

	@Override
	public float getQuadSize(float partial) {
		return this.size * (0.7F + 0.3F * this.swell(partial));
	}

	@Override
	protected int getLightCoords(float partial) {
		return FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	/** Makes glows of one size; the small ones vary a little. */
	record Provider(SpriteSet sprites, float size, float strength, int lifetime) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
			double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new GlowParticle(level, x, y, z, this.sprites.get(random), this.size * Mth.randomBetween(random, 0.85F, 1.15F), this.strength, this.lifetime);
		}
	}
}
