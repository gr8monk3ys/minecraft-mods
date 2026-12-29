package io.github.gr8monk3ys.weatherwise.sign;

import io.github.gr8monk3ys.weatherwise.WeatherwiseRules;
import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gamerules.GameRules;

/** Reads the coming weather and passes the signs on to players, bees and frogs (design spec rules 1 to 6). */
public final class Signs {
	private static final int EVERY = 40;
	/** One croak in this many looks, for each frog: about every eight seconds. */
	private static final int CROAK = 4;

	private Signs() {
	}

	public static void init() {
		PayloadTypeRegistry.clientboundPlay().register(OutlookPayload.TYPE, OutlookPayload.CODEC);
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % EVERY == 0) {
				tick(level);
			}
		});
	}

	/** Ticks until rain in this world, or {@link Outlook#UNKNOWN}: with the rule off, and where there is no weather. */
	public static int ticksToRain(ServerLevel level) {
		if (!level.getGameRules().get(WeatherwiseRules.SIGNS) || !level.canHaveWeather()) {
			return Outlook.UNKNOWN;
		}

		var weather = level.getWeatherData();
		return Outlook.ticksToRain(level.getGameRules().get(GameRules.ADVANCE_WEATHER), weather.isRaining(), weather.getClearWeatherTime(), weather.getRainTime());
	}

	/** Whether bees should head home and frogs speak up. */
	public static boolean rainAtTheDoor(ServerLevel level) {
		return Outlook.atTheDoor(ticksToRain(level));
	}

	private static void tick(ServerLevel level) {
		int ticks = ticksToRain(level);
		OutlookPayload payload = new OutlookPayload(Outlook.at(ticks));
		for (ServerPlayer player : level.players()) {
			// Players without the mod still see the bees and hear the frogs.
			if (ServerPlayNetworking.canSend(player, OutlookPayload.TYPE)) {
				ServerPlayNetworking.send(player, payload);
			}
		}

		if (Outlook.atTheDoor(ticks)) {
			croak(level);
		}
	}

	/** Frogs near players call much more than usual; returns how many did. */
	public static int croak(ServerLevel level) {
		int croaks = 0;
		for (Frog frog : level.getEntities(EntityTypeTest.forClass(Frog.class), Frog::isAlive)) {
			if (frog.getRandom().nextInt(CROAK) == 0 && level.hasNearbyAlivePlayer(frog.getX(), frog.getY(), frog.getZ(), 24.0)) {
				level.playSound(null, frog, SoundEvents.FROG_AMBIENT, SoundSource.NEUTRAL, 1.0F, 0.9F + frog.getRandom().nextFloat() * 0.2F);
				croaks++;
			}
		}

		return croaks;
	}
}
