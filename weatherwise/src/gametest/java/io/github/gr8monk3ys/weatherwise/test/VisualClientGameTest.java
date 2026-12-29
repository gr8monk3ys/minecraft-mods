package io.github.gr8monk3ys.weatherwise.test;

import io.github.gr8monk3ys.weatherwise.client.SkySigns;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;

/** The same evening, morning and night with and without their signs, and a check that every string resolves. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground.
	private static final int Y = -60;

	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			// Keeps the chat out of the pictures.
			server.runCommand("gamerule send_command_feedback false");
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("gamerule random_tick_speed 0");
			assertResourcesResolve(context);

			// The test world holds the weather still, and signs need weather that changes.
			server.runCommand("gamerule advance_weather true");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamemode spectator @a");
			picture(context, server, "sunset-plain", 12600, 20_000, "90 -5");
			picture(context, server, "sunset-red", 12600, 60_000, "90 -5");
			picture(context, server, "sunrise-plain", 23400, 60_000, "-90 -5");
			picture(context, server, "sunrise-red", 23400, 10_000, "-90 -5");
			picture(context, server, "moon-plain", 15500, 60_000, "-90 -35");
			assertRing(picture(context, server, "moon-ring", 15500, 10_000, "-90 -35"));
			assertRing(picture(context, server, "moon-ring-overhead", 18000, 10_000, "90 -80"));
			context.runOnClient(client -> {
				if (SkySigns.ring() < 0.5F) {
					throw new AssertionError("the ring round the moon is only at " + SkySigns.ring());
				}
			});
		}
	}

	/** One look at the sky with the rain {@code clearFor} ticks away, once the signs have had time to show. */
	private static Path picture(ClientGameTestContext context, TestServerContext server, String name, int time, int clearFor, String look) {
		server.runCommand("time set " + time);
		server.runCommand("weather clear " + clearFor);
		server.runCommand("tp @a 0 %d 0 %s".formatted(Y + 3, look));
		context.waitTicks(220);
		return context.takeScreenshot(name);
	}

	/** Looks at the picture itself: beside the moon there is a dark gap and then a pale band. */
	private static void assertRing(Path picture) {
		try {
			BufferedImage image = ImageIO.read(picture.toFile());
			double gap = brightness(image, 740, 760);
			double band = brightness(image, 785, 815);
			if (band - gap < 15.0) {
				throw new AssertionError("no ring round the moon in " + picture + ": brightness " + band + " in the ring and " + gap + " inside it");
			}
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private static double brightness(BufferedImage image, int fromX, int toX) {
		double sum = 0.0;
		int pixels = 0;
		for (int x = fromX; x < toX; x++) {
			for (int y = 265; y < 285; y++) {
				int rgb = image.getRGB(x, y);
				sum += ((rgb >> 16 & 255) + (rgb >> 8 & 255) + (rgb & 255)) / 3.0;
				pixels++;
			}
		}

		return sum / pixels;
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("gamerule.weatherwise.signs")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("weatherwise:"))
					.filter(line -> line.contains("WARN") || line.contains("ERROR"))
					.toList();
				if (!problems.isEmpty()) {
					throw new AssertionError("resource problems in the log:\n" + String.join("\n", problems));
				}
			} catch (IOException e) {
				throw new AssertionError("could not read " + log, e);
			}
		});
	}
}
