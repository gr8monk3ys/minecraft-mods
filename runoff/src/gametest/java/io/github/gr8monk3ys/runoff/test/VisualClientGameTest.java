package io.github.gr8monk3ys.runoff.test;

import io.github.gr8monk3ys.runoff.streak.Streaks;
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
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;

/** Streaked walls in several stones, and a check that every string and texture resolves. */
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

			// A house front: copper along the top of the left half, iron bars in the windows of the right half.
			String[] walls = {"white_concrete", "stone_bricks", "bricks", "oak_planks"};
			for (int i = 0; i < walls.length; i++) {
				server.runCommand("fill %d %d 0 %d %d 0 minecraft:%s".formatted(i * 4, Y, i * 4 + 3, Y + 6, walls[i]));
			}

			server.runCommand("fill 0 %d 0 7 %d 0 minecraft:oxidized_cut_copper".formatted(Y + 7, Y + 7));
			for (int x : new int[] {9, 10, 13, 14}) {
				server.runCommand("fill %d %d 0 %d %d 0 minecraft:iron_bars[east=true,west=true]".formatted(x, Y + 4, x, Y + 5));
			}

			server.runOnServer(s -> {
				for (int i = 0; i < 12; i++) {
					for (int x = 0; x < 8; x++) {
						Streaks.grow(s.overworld(), new BlockPos(x, Y + 7, 0), Direction.SOUTH, Streaks.Kind.COPPER);
					}

					for (int x : new int[] {9, 10, 13, 14}) {
						Streaks.grow(s.overworld(), new BlockPos(x, Y + 4, 0), Direction.SOUTH, Streaks.Kind.RUST);
					}
				}
			});
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 7.5 %d 11 facing 7.5 %d 0".formatted(Y + 4, Y + 3));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("house-front");

			server.runCommand("tp @a 9.5 %d 4 facing 9.5 %d 0".formatted(Y + 2, Y + 3));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("rust-close-up");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("block.runoff.copper_streaks", "block.runoff.rust_streaks", "gamerule.runoff.copper_streaks", "gamerule.runoff.rust_streaks")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("runoff:"))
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
