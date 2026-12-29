package io.github.gr8monk3ys.rootbridges.test;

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
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;

/** Renders a bridge at every age between two banks, and checks that every string and texture resolves. */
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

			// Two banks four blocks high with a mangrove on the west one, and a three-wide bridge that is thick at the
			// tree, knitted in the middle, thin after that and still bamboo at the far end.
			server.runCommand("fill -8 %d -3 -1 %d 3 minecraft:mud".formatted(Y, Y + 3));
			server.runCommand("fill 13 %d -3 19 %d 3 minecraft:mud".formatted(Y, Y + 3));
			server.runCommand("fill 0 %d -3 12 %d 3 minecraft:water".formatted(Y, Y));
			server.runCommand("fill -2 %d -1 -1 %d 1 minecraft:mangrove_roots".formatted(Y + 3, Y + 3));
			server.runCommand("fill -2 %d 0 -2 %d 0 minecraft:mangrove_roots".formatted(Y + 4, Y + 5));
			server.runCommand("fill -4 %d -2 0 %d 2 minecraft:mangrove_leaves[persistent=true]".formatted(Y + 9, Y + 10));
			server.runCommand("fill -2 %d 0 -2 %d 0 minecraft:mangrove_log".formatted(Y + 6, Y + 10));
			for (int x = 0; x <= 12; x++) {
				String block = x < 5 ? "rootbridges:living_root[axis=x,age=2]"
					: x < 8 ? "rootbridges:living_root[axis=x,age=1]"
					: x < 11 ? "rootbridges:living_root[axis=x,age=0]" : "minecraft:bamboo_block[axis=x]";
				server.runCommand("fill %d %d -1 %d %d 1 %s".formatted(x, Y + 3, x, Y + 3, block));
			}

			for (int x : new int[] {1, 4}) {
				server.runCommand("setblock %d %d 1 rootbridges:living_root[axis=y,age=%d]".formatted(x, Y + 4, x == 1 ? 2 : 1));
			}

			server.runCommand("setblock 7 %d 1 rootbridges:living_root[axis=y,age=0]".formatted(Y + 4));
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 6 %d 9 facing 6 %d 0".formatted(Y + 8, Y + 3));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("bridge");

			server.runCommand("tp @a 3 %d 5 facing 5 %d 0".formatted(Y + 1, Y + 4));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("from-below");

			server.runCommand("tp @a 8 %d 3 facing 6 %d 0".formatted(Y + 5, Y + 3));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("ages");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("block.rootbridges.living_root", "gamerule.rootbridges.growth_speed")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("rootbridges:"))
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
