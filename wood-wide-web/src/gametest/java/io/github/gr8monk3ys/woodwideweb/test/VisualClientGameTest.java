package io.github.gr8monk3ys.woodwideweb.test;

import io.github.gr8monk3ys.woodwideweb.web.Network;
import io.github.gr8monk3ys.woodwideweb.web.WebGrowth;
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

/** Brushes a networked tree's mushroom and screenshots the threads to another tree and a sapling. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground (grass at -61).
	private static final int Y = -60;
	private static final BlockPos ROOT = new BlockPos(0, Y, 0);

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

			// Superflat ground is grass on dirt; roots stand on dirt, mushrooms on podzol.
			for (int x : new int[] {0, 9}) {
				server.runCommand("setblock %d %d 0 minecraft:dirt".formatted(x, Y - 1));
				server.runCommand("fill %d %d 0 %d %d 0 minecraft:oak_log".formatted(x, Y, x, Y + 4));
				server.runCommand("fill %d %d -2 %d %d 2 minecraft:oak_leaves[persistent=true] keep".formatted(x - 2, Y + 3, x + 2, Y + 5));
				server.runCommand("setblock %d %d -1 minecraft:podzol".formatted(x, Y - 1));
				server.runCommand("setblock %d %d -1 minecraft:brown_mushroom".formatted(x, Y));
			}

			server.runCommand("setblock 4 %d -3 minecraft:oak_sapling".formatted(Y));
			server.runCommand("gamemode creative @a");
			server.runCommand("tp @a 4.5 %d -6.5 facing 4.5 %d -1".formatted(Y + 3, Y));
			server.runCommand("item replace entity @a weapon.mainhand with minecraft:brush");
			context.waitTicks(20);
			connection.waitForChunksRender();

			// A real brush click on the first tree's mushroom, then the same threads drawn again for the picture.
			context.getInput().lookAt(ROOT.north());
			context.waitTick();
			context.getInput().pressKey(options -> options.keyUse);
			server.runOnServer(minecraft -> {
				var level = minecraft.overworld();
				Network.Tree tree = Network.treeAt(level, ROOT);
				if (tree == null) {
					throw new AssertionError("the first tree is not networked");
				}

				int threads = WebGrowth.showThreads(level, tree);
				if (threads != 2) {
					throw new AssertionError("expected threads to one tree and one sapling, got " + threads);
				}
			});
			context.waitTicks(2);
			context.runOnClient(client -> client.gui.hud.toggle());
			context.takeScreenshot("threads");
		}
	}

	private static void assertStringsResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String rule : List.of("network", "link_radius", "mother_tree_bonus")) {
				if (!Language.getInstance().has("gamerule.woodwideweb." + rule)) {
					throw new AssertionError("no translation for gamerule.woodwideweb." + rule);
				}
			}

			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("woodwideweb"))
					.filter(line -> line.contains("WARN") || line.contains("ERROR"))
					.toList();
				if (!problems.isEmpty()) {
					throw new AssertionError("problems in the log:\n" + String.join("\n", problems));
				}
			} catch (IOException e) {
				throw new AssertionError("could not read " + log, e);
			}
		});
	}
}
