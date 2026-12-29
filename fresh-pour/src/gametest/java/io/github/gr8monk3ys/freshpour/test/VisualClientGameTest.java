package io.github.gr8monk3ys.freshpour.test;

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
import net.minecraft.world.item.DyeColor;

/** Every kind of print on every colour of concrete, checked for missing strings and textures. */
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

			// A floor with a column for each colour and a row for each kind of print, then a trail crossing another.
			String[] kinds = {"boots", "paws", "hooves", "claws", "hand"};
			DyeColor[] colours = DyeColor.values();
			for (int x = 0; x < colours.length; x++) {
				server.runCommand("fill %d %d 0 %d %d 5 minecraft:%s_concrete".formatted(x, Y, x, Y, colours[x].getSerializedName()));
				for (int row = 0; row < kinds.length; row++) {
					server.runCommand("setblock %d %d %d freshpour:prints[%s=north]".formatted(x, Y + 1, row, kinds[row]));
				}

				server.runCommand("setblock %d %d 5 freshpour:prints[paws=east%s]".formatted(x, Y + 1, x % 3 == 0 ? ",boots=north" : ""));
			}

			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 7.5 %d 8 facing 7.5 %d 2.5".formatted(Y + 7, Y));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("all-prints");

			server.runCommand("tp @a 2 %d 8 facing 2 %d 3".formatted(Y + 3, Y));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("close-up");
		}
	}

	private static void assertResourcesResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String key : List.of("block.freshpour.prints", "gamerule.freshpour.wet_seconds")) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("freshpour:"))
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
