package io.github.gr8monk3ys.seasoned.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.sounds.SoundSource;

/** Renders the cookers and saves screenshots to look at by hand. */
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
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("gamemode spectator @a");
			server.runCommand("setblock 2 %d 0 minecraft:campfire".formatted(Y));
			server.runCommand("setblock 4 %d 0 minecraft:smoker".formatted(Y));
			server.runCommand("tp @a 3 %d 4 facing 3 %d 0".formatted(Y + 1, Y));
			context.waitTicks(20);
			connection.waitForChunksRender();
			context.takeScreenshot("cookers");
		}
	}
}
