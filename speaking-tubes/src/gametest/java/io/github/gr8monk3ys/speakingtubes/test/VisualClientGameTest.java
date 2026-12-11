package io.github.gr8monk3ys.speakingtubes.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;

/** Renders every tube age, a corner and mouths, and checks every Speaking Tubes string resolves. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground.
	private static final int Y = -60;
	private static final List<String> AGES = List.of("", "exposed_", "weathered_", "oxidized_");

	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("gamerule random_tick_speed 0");
			assertStringsResolve(context);

			// One row per age: a straight run, a corner going up, and a lone tube (a mouth on every side).
			for (int i = 0; i < AGES.size(); i++) {
				int z = i * 2;
				String tube = "speakingtubes:waxed_" + AGES.get(i) + "copper_tube";
				server.runCommand("fill 0 %d %d 4 %d %d %s".formatted(Y, z, Y, z, tube));
				server.runCommand("fill 4 %d %d 4 %d %d %s".formatted(Y + 1, z, Y + 2, z, tube));
				server.runCommand("setblock 7 %d %d %s".formatted(Y, z, tube));
			}

			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 3 %d 12 facing 3 %d 3".formatted(Y + 3, Y));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("tubes");

			server.runCommand("tp @a -2.5 %d 0.5 facing 0.5 %d 0.5".formatted(Y + 0, Y));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("mouth-close-up");
		}
	}

	private static void assertStringsResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String age : AGES) {
				requireString("block.speakingtubes." + age + "copper_tube");
				requireString("block.speakingtubes.waxed_" + age + "copper_tube");
			}

			for (String rule : List.of("relay", "relay_wakes_wardens", "max_network_size")) {
				requireString("gamerule.speakingtubes." + rule);
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			assertNoResourceWarnings();
		});
	}

	private static void assertNoResourceWarnings() {
		Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
		try {
			List<String> problems = Files.readAllLines(log).stream()
				.filter(line -> line.contains("speakingtubes:"))
				.filter(line -> line.contains("WARN") || line.contains("ERROR"))
				.toList();
			if (!problems.isEmpty()) {
				throw new AssertionError("resource problems in the log:\n" + String.join("\n", problems));
			}
		} catch (IOException e) {
			throw new AssertionError("could not read " + log, e);
		}
	}

	private static void requireString(String key) {
		if (!Language.getInstance().has(key)) {
			throw new AssertionError("no translation for " + key);
		}
	}
}
