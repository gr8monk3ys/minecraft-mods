package io.github.gr8monk3ys.earworms.test;

import io.github.gr8monk3ys.earworms.logic.Known;
import io.github.gr8monk3ys.earworms.logic.Memory;
import io.github.gr8monk3ys.earworms.logic.Tune;
import io.github.gr8monk3ys.earworms.song.Ears;
import io.github.gr8monk3ys.earworms.song.Humming;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.locale.Language;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.entity.EntityTypeTest;

/** A villager humming a tune it learned: note particles over its head. Also checks the strings and the log. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground (grass at -61).
	private static final int Y = -60;
	private static final Tune TUNE = new Tune(List.of(0, 4, 7, 12, 16, 19, 24, 19));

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
			assertStringsResolve(context);

			server.runCommand("summon minecraft:villager 0.5 %d 0.5 {NoAI:1b,Rotation:[180f,0f]}".formatted(Y));
			for (int x = -2; x <= 2; x++) {
				server.runCommand("setblock %d %d 2 minecraft:note_block".formatted(x, Y));
			}

			server.runCommand("gamemode spectator @a");
			server.runCommand("tp @a 0.5 %d -3.2 facing 0.5 %d 0.5".formatted(Y + 1, Y + 1));
			context.waitTicks(20);
			connection.waitForChunksRender();

			server.runOnServer(minecraft -> {
				var level = minecraft.overworld();
				List<? extends Villager> villagers = level.getEntities(EntityTypeTest.forClass(Villager.class), v -> v.getType() == EntityTypes.VILLAGER);
				if (villagers.size() != 1) {
					throw new AssertionError("expected one villager, found " + villagers.size());
				}

				Villager villager = villagers.getFirst();
				Memory memory = new Memory();
				memory.learn(TUNE);
				Ears.set(villager, memory);
				Humming.start(villager, new Known(TUNE, Optional.empty()));
			});
			// Four notes in, so a few note particles are in the air at once.
			context.waitTicks(4 * Humming.NOTE_TICKS + 2);
			context.runOnClient(client -> client.gui.hud.toggle());
			context.takeScreenshot("humming");
		}
	}

	private static void assertStringsResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String rule : List.of("learning", "discount_percent", "hum_cooldown")) {
				if (!Language.getInstance().has("gamerule.earworms." + rule)) {
					throw new AssertionError("no translation for gamerule.earworms." + rule);
				}
			}

			Path log = FabricLoader.getInstance().getGameDir().resolve("logs/latest.log");
			try {
				List<String> problems = Files.readAllLines(log).stream()
					.filter(line -> line.contains("earworms"))
					.filter(line -> line.contains("WARN") || line.contains("ERROR"))
					// The dev classpath lists a client resources folder this mod doesn't need; a player's jar has no such entry.
					.filter(line -> !line.contains("Class path entries reference missing files"))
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
