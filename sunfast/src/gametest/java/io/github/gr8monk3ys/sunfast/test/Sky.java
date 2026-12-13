package io.github.gr8monk3ys.sunfast.test;

import java.util.function.Predicate;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

/**
 * Waits for the weather and time a test needs before running it. Test environments set the weather when their batch
 * starts, but rain fades out over many ticks after a rainy batch, so a test checks the sky itself rather than assume it.
 */
final class Sky {
	static final int MAX_WAIT = 250;
	static final Predicate<ServerLevel> CLEAR_DAY = level -> level.isBrightOutside() && !level.isRaining() && !level.isThundering();
	static final Predicate<ServerLevel> NIGHT = level -> !level.isBrightOutside();
	static final Predicate<ServerLevel> RAIN = ServerLevel::isRaining;

	private Sky() {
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

		helper.assertTrue(waited < MAX_WAIT, "the sky never became " + what + " (raining " + helper.getLevel().isRaining()
			+ ", bright " + helper.getLevel().isBrightOutside() + ")");
		helper.runAfterDelay(1, () -> poll(helper, wanted, what, body, waited + 1));
	}
}
