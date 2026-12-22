package io.github.gr8monk3ys.sunfast.test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;

/** The player who waxes, scrapes or dyes wool hears it themselves, once, like copper in vanilla (design spec rules 3 and 4). */
public class WaxClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground.
	private static final BlockPos WOOL = new BlockPos(0, -60, 0);

	@Override
	public void runTest(ClientGameTestContext context) {
		// Sounds still reach a listener at zero volume.
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));
		List<String> heard = new CopyOnWriteArrayList<>();
		SoundEventListener listener = (sound, events, range, last) -> heard.add(sound.getIdentifier().toString());
		context.runOnClient(client -> client.getSoundManager().addListener(listener));

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			server.runCommand("gamerule random_tick_speed 0");
			server.runCommand("gamemode survival @a");
			server.runCommand("kill @e[type=!player]");
			server.runCommand("setblock %d %d %d sunfast:faded_red_wool".formatted(WOOL.getX(), WOOL.getY(), WOOL.getZ()));
			server.runCommand("tp @a 0.5 %d 2.6".formatted(WOOL.getY()));
			server.runCommand("item replace entity @a hotbar.0 with honeycomb");
			server.runCommand("item replace entity @a hotbar.1 with iron_axe");
			server.runCommand("item replace entity @a hotbar.2 with red_dye");
			connection.waitForClientboundPackets();
			context.waitTicks(5);

			use(context, connection, heard, 0, "minecraft:item.honeycomb.wax_on", "sunfast:faded_red_wool");
			use(context, connection, heard, 1, "minecraft:item.axe.wax_off", "sunfast:faded_red_wool");
			use(context, connection, heard, 2, "minecraft:item.dye.use", "minecraft:red_wool");
		} finally {
			context.runOnClient(client -> client.getSoundManager().removeListener(listener));
		}
	}

	private static void use(ClientGameTestContext context, TestServerConnection connection, List<String> heard, int hotbar, String sound, String block) {
		context.getInput().pressKey(options -> options.keyHotbarSlots[hotbar]);
		context.getInput().lookAt(WOOL);
		context.waitTicks(2);
		heard.clear();
		context.getInput().pressKey(options -> options.keyUse);
		connection.waitForServerboundPackets();
		connection.waitForClientboundPackets();
		context.waitTicks(3);
		String now = context.computeOnClient(client -> BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(WOOL).getBlock()).toString());
		long times = heard.stream().filter(sound::equals).count();
		if (times != 1 || !now.equals(block)) {
			throw new AssertionError("expected to hear " + sound + " once and see " + block + ", but heard " + heard + " and see " + now);
		}
	}
}
