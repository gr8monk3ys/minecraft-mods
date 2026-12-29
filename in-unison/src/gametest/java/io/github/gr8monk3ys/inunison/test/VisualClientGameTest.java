package io.github.gr8monk3ys.inunison.test;

import io.github.gr8monk3ys.inunison.swarm.Bushes;
import io.github.gr8monk3ys.inunison.swarm.Swarm;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

/** A bank of settled bushes between flashes and in one, and a check that every string resolves. */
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

			// A pond with bushes round it, taken through eight nights at once.
			server.runCommand("time set 18000");
			server.runCommand("gamerule advance_time false");
			server.runCommand("fill -5 %d -9 5 %d -3 minecraft:water".formatted(Y - 1, Y - 1));
			int[][] spots = {{-6, -3}, {-4, -2}, {-1, -2}, {2, -2}, {5, -2}, {6, -5}, {6, -8}, {-6, -7}, {-3, -10}, {1, -10}, {4, -10}};
			for (int[] spot : spots) {
				server.runCommand("setblock %d %d %d minecraft:firefly_bush".formatted(spot[0], Y, spot[1]));
			}

			server.runOnServer(s -> {
				List<BlockPos> bushes = new ArrayList<>();
				for (int[] spot : spots) {
					bushes.add(new BlockPos(spot[0], Y, spot[1]));
				}

				for (int night = 0; night < 8; night++) {
					Swarm.night(s.overworld(), bushes);
				}

				List<Double> beats = bushes.stream().map(pos -> Bushes.beat(s.overworld(), pos)).toList();
				if (bushes.stream().anyMatch(pos -> Swarm.strength(s.overworld(), pos, bushes) == 0)) {
					throw new AssertionError("still out of step after eight nights: " + beats);
				}
			});
			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 0 %d 2.5 facing 0 %d -5".formatted(Y + 3, Y));
			context.waitTicks(60);
			connection.waitForChunksRender();
			// Wait for the flash itself, then take one picture in it and one after it.
			BlockPos bush = new BlockPos(-1, Y, -2);
			for (int i = 0; i < 200 && server.computeOnServer(s -> Swarm.signal(s.overworld(), bush)) == 0; i++) {
				context.waitTick();
			}

			context.waitTicks(4);
			context.takeScreenshot("flash");
			context.waitTicks(38);
			context.takeScreenshot("between-flashes");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("gamerule.inunison.flashing")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("inunison:"))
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
