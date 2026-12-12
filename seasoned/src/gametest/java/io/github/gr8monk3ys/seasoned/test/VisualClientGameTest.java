package io.github.gr8monk3ys.seasoned.test;

import io.github.gr8monk3ys.seasoned.client.SeasonedClient;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Renders the cookers and a seasoned item's tooltip, and checks that every string resolves. */
public class VisualClientGameTest implements FabricClientGameTest {
	// The default test world is superflat; this is the first air block above the ground.
	private static final int Y = -60;
	// The survival inventory's background size, in GUI pixels.
	private static final int IMAGE_WIDTH = 176;
	private static final int IMAGE_HEIGHT = 166;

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
			cookers(context, server, connection);
			tooltips(context, server, connection);
		}
	}

	private static void cookers(ClientGameTestContext context, TestServerContext server, TestServerConnection connection) {
		server.runCommand("gamemode spectator @a");
		server.runCommand("setblock 2 %d 0 minecraft:campfire".formatted(Y));
		server.runCommand("setblock 4 %d 0 minecraft:smoker".formatted(Y));
		server.runCommand("tp @a 3 %d 4 facing 3 %d 0".formatted(Y + 1, Y));
		context.waitTicks(20);
		connection.waitForChunksRender();
		context.takeScreenshot("cookers");
	}

	private static void tooltips(ClientGameTestContext context, TestServerContext server, TestServerConnection connection) {
		server.runCommand("gamemode survival @a");
		server.runCommand("clear @a");
		// Hotbar slots 0-3: plain, lightly, well and master seasoned cod. The /give syntax also checks
		// that the component is registered under the name players and datapacks will type.
		server.runCommand("give @a minecraft:cooked_cod");
		for (SeasoningTier tier : List.of(SeasoningTier.LIGHTLY, SeasoningTier.WELL, SeasoningTier.MASTER)) {
			server.runCommand("item replace entity @a hotbar.%d with minecraft:cooked_cod[seasoned:seasoning=%d]".formatted(tier.level(), tier.level()));
		}

		connection.waitForClientboundPackets();
		context.waitTicks(2);
		context.runOnClient(client -> {
			assertTooltip(client, 0, null);
			assertTooltip(client, 1, SeasoningTier.LIGHTLY);
			assertTooltip(client, 2, SeasoningTier.WELL);
			assertTooltip(client, 3, SeasoningTier.MASTER);
		});

		context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
		hoverHotbar(context, 3);
		context.takeScreenshot("master-cod-tooltip");
		hoverHotbar(context, 0);
		context.takeScreenshot("plain-cod-tooltip");
		context.setScreen(() -> null);
	}

	private static void assertTooltip(Minecraft client, int slot, SeasoningTier expected) {
		ItemStack stack = client.player.getInventory().getItem(slot);
		if (!stack.is(net.minecraft.world.item.Items.COOKED_COD)) {
			throw new AssertionError("hotbar slot " + slot + " holds " + stack + ", not cooked cod");
		}

		List<String> lines = stack.getTooltipLines(Item.TooltipContext.of(client.level), client.player, TooltipFlag.NORMAL)
				.stream().map(Component::getString).toList();
		for (SeasoningTier tier : List.of(SeasoningTier.LIGHTLY, SeasoningTier.WELL, SeasoningTier.MASTER)) {
			String name = Language.getInstance().getOrDefault(SeasonedClient.tierKey(tier));
			boolean shown = lines.contains(name);
			if (shown != (tier == expected)) {
				throw new AssertionError("slot " + slot + " tooltip " + lines + (shown ? " shows " : " lacks ") + name);
			}
		}

		if (expected != null && !"Cooked Cod".equals(lines.getFirst())) {
			throw new AssertionError("the tier line pushed the item name down: " + lines);
		}
	}

	private static void assertStringsResolve(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (SeasoningTier tier : List.of(SeasoningTier.LIGHTLY, SeasoningTier.WELL, SeasoningTier.MASTER)) {
				requireString(SeasonedClient.tierKey(tier));
			}

			requireString("gamerule.seasoned.seasoning");
			requireString("gamerule.seasoned.rain_strips_campfires");
		});
	}

	private static void requireString(String key) {
		if (!Language.getInstance().has(key)) {
			throw new AssertionError("no translation for " + key);
		}
	}

	private static void hoverHotbar(ClientGameTestContext context, int slot) {
		hover(context, 8 + 18 * slot + 8, 142 + 8);
	}

	private static void hover(ClientGameTestContext context, int imageX, int imageY) {
		double[] at = context.computeOnClient(client -> {
			Screen screen = client.gui.screen();
			double scale = (double) client.getWindow().getScreenWidth() / screen.width;
			return new double[] {
				((screen.width - IMAGE_WIDTH) / 2 + imageX) * scale,
				((screen.height - IMAGE_HEIGHT) / 2 + imageY) * scale
			};
		});
		context.getInput().setCursorPos(at[0], at[1]);
		context.waitTicks(2);
	}
}
