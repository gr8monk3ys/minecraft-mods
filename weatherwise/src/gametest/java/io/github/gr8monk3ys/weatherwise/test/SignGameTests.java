package io.github.gr8monk3ys.weatherwise.test;

import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import io.github.gr8monk3ys.weatherwise.sign.Signs;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Design spec rules 1 to 6. The weather belongs to the whole world, so each test has its environment to itself. */
public class SignGameTests {
	private static final String GARDEN = "weatherwise-test:garden";

	private static void weather(GameTestHelper helper, String weather) {
		MinecraftServer server = helper.getLevel().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "weather " + weather);
	}

	private static Outlook outlook(GameTestHelper helper) {
		return Outlook.at(Signs.ticksToRain(helper.getLevel()));
	}

	private static boolean beesStayIn(GameTestHelper helper) {
		return helper.getLevel().environmentAttributes()
			.getValue(EnvironmentAttributes.BEES_STAY_IN_HIVE, helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
	}

	/** Rain really does come when the signs say, on the very tick, and the signs stop once it is here. */
	@GameTest(structure = GARDEN, environment = "weatherwise-test:first", maxTicks = 600)
	public void theRainComesWhenTheSignsSay(GameTestHelper helper) {
		helper.setTime(6000);
		ServerLevel level = helper.getLevel();
		weather(helper, "clear 20000");
		helper.assertValueEqual(outlook(helper), Outlook.UNSURE, "outlook in between");
		weather(helper, "clear 10000");
		helper.assertValueEqual(outlook(helper), Outlook.RAIN_COMING, "outlook half a day ahead");
		weather(helper, "clear 30000");
		helper.assertValueEqual(outlook(helper), Outlook.FAIR, "outlook a day and more ahead");
		// Rain left over from another test takes five seconds to fade, and bees mind it until it has. After that, the game
		// works out what bees should do once a tick, so the second look waits for the next.
		helper.runAfterDelay(130, () -> {
			helper.assertFalse(beesStayIn(helper), "bees should be out on a fair noon");
			weather(helper, "clear 200");
		});
		helper.runAfterDelay(133, () -> {
			helper.assertTrue(beesStayIn(helper), "bees should feel rain ten seconds off");
			int due = Signs.ticksToRain(level);
			helper.runAfterDelay(due - 2, () -> helper.assertFalse(level.getWeatherData().isRaining(), "rain came early"));
			helper.runAfterDelay(due + 2, () -> {
				helper.assertTrue(level.getWeatherData().isRaining(), "no rain when it was due");
				helper.assertValueEqual(outlook(helper), Outlook.UNSURE, "outlook while it rains");
				helper.succeed();
			});
		});
	}

	@GameTest(structure = GARDEN, environment = "weatherwise-test:second", maxTicks = 1200)
	public void aBeeInTheOpenGoesHomeBeforeTheRain(GameTestHelper helper) {
		helper.setTime(6000);
		weather(helper, "clear 30000");
		BlockPos hive = new BlockPos(1, 2, 4);
		helper.setBlock(hive.below(), Blocks.OAK_LOG);
		helper.setBlock(hive, Blocks.BEEHIVE);
		Bee bee = helper.spawn(EntityTypes.BEE, new BlockPos(5, 2, 4));
		bee.setHivePos(helper.absolutePos(hive));
		helper.runAfterDelay(300, () -> {
			helper.assertTrue(bee.isAlive() && !bee.isRemoved(), "the bee went in with a fair day ahead");
			weather(helper, "clear 2000");
			helper.succeedWhen(() -> {
				helper.assertFalse(helper.getLevel().getWeatherData().isRaining(), "it is raining already");
				helper.assertTrue(bee.isRemoved(), "the bee is still out");
			});
		});
	}

	@GameTest(structure = GARDEN, environment = "weatherwise-test:off", maxTicks = 300)
	public void theGameRuleHidesEverySign(GameTestHelper helper) {
		helper.setTime(6000);
		weather(helper, "clear 1000");
		helper.assertValueEqual(Signs.ticksToRain(helper.getLevel()), Outlook.UNKNOWN, "ticks to rain with signs off");
		// Rain left over from another test takes five seconds to fade, and bees mind it until it has.
		helper.runAfterDelay(150, () -> {
			helper.assertFalse(beesStayIn(helper), "bees with signs off");
			helper.succeed();
		});
	}
}
