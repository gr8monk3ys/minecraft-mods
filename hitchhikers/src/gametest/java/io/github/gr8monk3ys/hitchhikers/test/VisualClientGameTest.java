package io.github.gr8monk3ys.hitchhikers.test;

import io.github.gr8monk3ys.hitchhikers.logic.Odds;
import io.github.gr8monk3ys.hitchhikers.seed.Sowing;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Sheep on a path that has come into flower, and a check that every string resolves. */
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

			// Seeds dropped along a line between two pens, brought up at once by looking ten minutes ahead.
			Block[] plants = {Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.SHORT_GRASS, Blocks.ALLIUM, Blocks.DANDELION};
			server.runOnServer(s -> {
				for (int i = 0; i < 14; i++) {
					Sowing.sow(s.overworld(), new BlockPos(i * 2, Y, i % 3 == 0 ? 1 : i % 3 == 1 ? 0 : -1), plants[i % plants.length]);
				}

				Sowing.sprout(s.overworld(), s.overworld().getGameTime() + Odds.SPROUT_LEAST + Odds.SPROUT_SPREAD);
			});
			for (int x : new int[] {4, 9, 13}) {
				server.runCommand("summon minecraft:sheep %d %d 0.5 {NoAI:1b,Rotation:[-90f,0f]}".formatted(x, Y));
			}

			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 9 %d 9 facing 9 %d 0".formatted(Y + 4, Y));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("path-in-flower");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("gamerule.hitchhikers.seeds", "gamerule.hitchhikers.plants_per_area")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("hitchhikers:"))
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
