package io.github.gr8monk3ys.stalacpipe.test;

import io.github.gr8monk3ys.stalacpipe.stone.Striking;
import io.github.gr8monk3ys.stalacpipe.stone.Tunings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;

/** Strikes a small organ of tuned dripstone, and checks that every string resolves. */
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

			// A little organ: a ceiling with water on it, stones from 1 to 6 long, and stalagmites under them.
			server.runCommand("fill -4 %d 0 4 %d 0 minecraft:dripstone_block".formatted(Y + 9, Y + 9));
			server.runCommand("fill -5 %d -1 5 %d 1 minecraft:glass".formatted(Y + 10, Y + 10));
			server.runCommand("fill -4 %d 0 4 %d 0 minecraft:water".formatted(Y + 10, Y + 10));
			for (int i = 0; i < 5; i++) {
				int x = -4 + 2 * i;
				server.runCommand("setblock %d %d 0 minecraft:dripstone_block".formatted(x, Y));
				server.runCommand("setblock %d %d 0 minecraft:pointed_dripstone[vertical_direction=up]".formatted(x, Y + 1));
				for (int k = 0; k <= i; k++) {
					server.runCommand("setblock %d %d 0 minecraft:pointed_dripstone[vertical_direction=down]".formatted(x, Y + 8 - k));
				}
			}

			server.runOnServer(s -> {
				for (int i = 0; i < 5; i++) {
					Tunings.tune(s.overworld(), new BlockPos(-4 + 2 * i, Y + 8, 0), i % 3);
				}
			});
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 0 %d 10 facing 0 %d 0".formatted(Y + 4, Y + 4));
			context.waitTicks(20);
			connection.waitForChunksRender();
			server.runOnServer(s -> {
				for (int i = 0; i < 5; i++) {
					Striking.strike(s.overworld(), new BlockPos(-4 + 2 * i, Y + 8, 0), null);
				}
			});
			context.waitTicks(3);
			context.takeScreenshot("organ");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("gamerule.stalacpipe.drips", "gamerule.stalacpipe.drip_interval")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("stalacpipe:"))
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
