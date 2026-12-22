package io.github.gr8monk3ys.sunfast.test;

import java.util.concurrent.locks.LockSupport;
import java.util.function.Predicate;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Waits for the weather and time a test needs before running it. Test environments set the weather when their batch
 * starts, but rain fades out over many ticks after a rainy batch, so a test checks the sky itself rather than assume it.
 */
final class Sky {
	static final int MAX_WAIT = 250;
	private static final long WAIT_NANOS = 10_000_000L;
	static final Predicate<ServerLevel> CLEAR_DAY = level -> level.isBrightOutside() && !level.isRaining() && !level.isThundering();
	static final Predicate<ServerLevel> NIGHT = level -> !level.isBrightOutside();
	static final Predicate<ServerLevel> RAIN = ServerLevel::isRaining;

	private Sky() {
	}

	/**
	 * Sets the weather with the /weather command, as a player would. A test environment's weather alone was not enough:
	 * once on CI the rain environment never turned the rain on after a sunny batch, so tests that need rain or a clear
	 * sky ask for it themselves as well.
	 */
	static void weather(GameTestHelper helper, String weather) {
		MinecraftServer server = helper.getLevel().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "weather " + weather);
	}

	/** Runs {@code body} once at least {@code delay} ticks have passed and the sky is as {@code wanted} says. */
	static void after(GameTestHelper helper, int delay, Predicate<ServerLevel> wanted, String what, Runnable body) {
		helper.runAfterDelay(delay, () -> poll(helper, wanted, what, body, 0));
	}

	private static void poll(GameTestHelper helper, Predicate<ServerLevel> wanted, String what, Runnable body, int waited) {
		if (wanted.test(helper.getLevel())) {
			body.run();
			return;
		}

		// The test server ticks as fast as it can, while light is worked out on another thread that a busy machine can
		// starve for hundreds of those ticks. Waiting has to take real time too.
		LockSupport.parkNanos(WAIT_NANOS);
		helper.assertTrue(waited < MAX_WAIT, "the sky never became " + what + " (raining " + helper.getLevel().isRaining()
			+ ", bright " + helper.getLevel().isBrightOutside() + ")");
		helper.runAfterDelay(1, () -> poll(helper, wanted, what, body, waited + 1));
	}
}
