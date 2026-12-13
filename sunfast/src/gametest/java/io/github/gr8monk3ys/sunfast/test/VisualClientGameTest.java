package io.github.gr8monk3ys.sunfast.test;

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
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.DyeColor;

/** Renders every colour at every stage as wool and carpet, plus trunk moss on a log, and checks every string resolves. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground.
	private static final int Y = -60;
	private static final List<String> STAGES = List.of("faded_", "bleached_", "pale_");

	private static String block(DyeColor colour, int stage, String shape) {
		String name = colour.getSerializedName() + "_" + shape;
		return stage == 0 ? "minecraft:" + name : "sunfast:" + STAGES.get(stage - 1) + name;
	}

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

			// A wall: one column per colour, full colour at the bottom and pale at the top. Carpets in rows in front of it.
			DyeColor[] colours = DyeColor.values();
			for (int x = 0; x < colours.length; x++) {
				for (int stage = 0; stage <= STAGES.size(); stage++) {
					server.runCommand("setblock %d %d 0 %s".formatted(x, Y + stage, block(colours[x], stage, "wool")));
					server.runCommand("setblock %d %d %d %s".formatted(x, Y, 2 + stage, block(colours[x], stage, "carpet")));
				}
			}

			// A log with trunk moss on its north and east faces, and waxed wool beside it.
			server.runCommand("fill 22 %d 2 22 %d 2 minecraft:oak_log".formatted(Y, Y + 3));
			server.runCommand("fill 22 %d 1 22 %d 1 sunfast:trunk_moss[south=true]".formatted(Y, Y + 3));
			server.runCommand("fill 23 %d 2 23 %d 2 sunfast:trunk_moss[west=true]".formatted(Y + 1, Y + 2));
			server.runCommand("setblock 20 %d 2 sunfast:waxed_red_wool".formatted(Y));
			server.runCommand("setblock 20 %d 2 sunfast:faded_red_wool[waxed=true]".formatted(Y + 1));

			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 7.5 %d 16 facing 7.5 %d 0".formatted(Y + 4, Y + 1));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("wool-and-carpet");

			server.runCommand("tp @a 25 %d -3 facing 22 %d 2".formatted(Y + 3, Y + 1));
			context.waitTicks(10);
			connection.waitForChunksRender();
			context.takeScreenshot("trunk-moss");
		}
	}

	private static void assertStringsResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			List<String> keys = new ArrayList<>(List.of("itemGroup.sunfast", "block.sunfast.trunk_moss"));
			for (DyeColor colour : DyeColor.values()) {
				for (String shape : List.of("wool", "carpet")) {
					keys.add("block.sunfast.waxed_" + colour.getSerializedName() + "_" + shape);
					for (String stage : STAGES) {
						keys.add("block.sunfast." + stage + colour.getSerializedName() + "_" + shape);
					}
				}
			}

			for (String rule : List.of("fading", "fade_speed", "north_moss")) {
				keys.add("gamerule.sunfast." + rule);
			}

			for (String key : keys) {
				if (!Language.getInstance().has(key)) {
					throw new AssertionError("no translation for " + key);
				}
			}

			// The game logs a warning for each model or texture it can't load; none may name this mod.
			assertNoResourceWarnings();
		});
	}

	private static void assertNoResourceWarnings() {
		Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
		try {
			List<String> problems = Files.readAllLines(log).stream()
				.filter(line -> line.contains("sunfast:"))
				.filter(line -> line.contains("WARN") || line.contains("ERROR"))
				.toList();
			if (!problems.isEmpty()) {
				throw new AssertionError("resource problems in the log:\n" + String.join("\n", problems));
			}
		} catch (IOException e) {
			throw new AssertionError("could not read " + log, e);
		}
	}
}
