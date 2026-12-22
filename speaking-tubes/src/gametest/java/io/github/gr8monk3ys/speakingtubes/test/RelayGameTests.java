package io.github.gr8monk3ys.speakingtubes.test;

import static io.github.gr8monk3ys.speakingtubes.test.Tubes.*;

import io.github.gr8monk3ys.speakingtubes.relay.RelayFeature;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class RelayGameTests {
	private static final String LONG = "speakingtubes-test:long";

	@GameTest(structure = LONG, maxTicks = 100)
	public void aVibrationAtOneMouthReachesASensorAtTheOther(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.UNAFFECTED), 20));
		vibrateAtStart(helper, GameEvent.STEP);
		succeedWhenActive(helper, sensor);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void freshCopperCarriesSixtyFourTubes(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.UNAFFECTED), 64));
		vibrateAtStart(helper, GameEvent.STEP);
		succeedWhenActive(helper, sensor);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void freshCopperDoesNotCarrySixtyFiveTubes(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.UNAFFECTED), 65));
		vibrateAtStart(helper, GameEvent.STEP);
		succeedIfQuiet(helper, sensor, 40);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void weatheredTubesDropAFootstep(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.WEATHERED), 12));
		vibrateAtStart(helper, GameEvent.STEP);
		succeedIfQuiet(helper, sensor, 40);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void weatheredTubesCarryANoteBlock(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.WEATHERED), 12));
		vibrateAtStart(helper, GameEvent.NOTE_BLOCK_PLAY);
		succeedWhenActive(helper, sensor);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void weatheredTubesCarryABell(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.WEATHERED), 12));
		helper.setBlock(new BlockPos(0, Y, Z), Blocks.BELL);
		vibrateAtStart(helper, GameEvent.BLOCK_CHANGE);
		succeedWhenActive(helper, sensor);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void oxidizedTubesCarryANoteBlock(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.OXIDIZED), 12));
		vibrateAtStart(helper, GameEvent.NOTE_BLOCK_PLAY);
		succeedWhenActive(helper, sensor);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void oxidizedTubesDropABell(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.OXIDIZED), 12));
		helper.setBlock(new BlockPos(0, Y, Z), Blocks.BELL);
		vibrateAtStart(helper, GameEvent.BLOCK_CHANGE);
		succeedIfQuiet(helper, sensor, 40);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void aWoolBlockPlugsTheLine(GameTestHelper helper) {
		BlockPos sensor = sensorAfter(helper, line(helper, waxed(WeatherState.UNAFFECTED), 20));
		helper.setBlock(new BlockPos(10, Y, Z), Blocks.WOOL.pick(DyeColor.WHITE));
		vibrateAtStart(helper, GameEvent.STEP);
		succeedIfQuiet(helper, sensor, 40);
	}

	@GameTest(structure = LONG, maxTicks = 100)
	public void aBranchReachesEveryMouth(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 30);
		for (int z = Z + 1; z <= 20; z++) {
			helper.setBlock(new BlockPos(10, Y, z), waxed(WeatherState.UNAFFECTED));
		}

		BlockPos east = sensorAfter(helper, new BlockPos(30, Y, Z));
		BlockPos south = new BlockPos(10, Y, 21);
		helper.setBlock(south, Blocks.SCULK_SENSOR);
		vibrateAtStart(helper, GameEvent.STEP);
		helper.succeedWhen(() -> {
			helper.assertTrue(isActive(helper, east), "the east branch's sensor did not hear the tube");
			helper.assertTrue(isActive(helper, south), "the south branch's sensor did not hear the tube");
		});
	}

	@GameTest(structure = LONG)
	public void mouthsThatBothHearItDoNotRelayToEachOther(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 3);
		Relays relays = Relays.watch(helper);
		// Above the middle tube: within 2 blocks of both mouths, so both hear it first-hand.
		vibrate(helper, GameEvent.STEP, new BlockPos(2, Y + 1, Z));
		helper.assertValueEqual(relays.events(), 0, "relays when both mouths heard it");
		// Next tick, before the first mouth only: replayed exactly once, at the other mouth, and never back again.
		helper.runAfterDelay(1, () -> {
			vibrateAtStart(helper, GameEvent.STEP);
			helper.assertValueEqual(relays.events(), 1, "relays for one vibration at one mouth");
			helper.succeed();
		});
	}

	@GameTest(structure = LONG)
	public void eachMouthRelaysAtMostEightVibrationsATick(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 10);
		Relays relays = Relays.watch(helper);
		for (int i = 0; i < RelayFeature.MAX_PER_TICK + 5; i++) {
			vibrateAtStart(helper, GameEvent.STEP);
		}

		helper.assertValueEqual(relays.events(), RelayFeature.MAX_PER_TICK, "relays from one mouth in one tick");
		helper.succeed();
	}

	@GameTest(structure = LONG)
	public void aRelayedVibrationHasNoSourceEntityUnlessWardensMayHearIt(GameTestHelper helper) {
		BlockPos mouth = line(helper, waxed(WeatherState.UNAFFECTED), 20);
		List<GameEvent.Context> heard = listenAt(helper, mouth.east());
		// Far from both mouths, so the pig's own vibrations don't reach the tube.
		Mob pig = helper.spawn(EntityTypes.PIG, new BlockPos(50, Y, 20));
		pig.setNoAi(true);
		helper.runAfterDelay(1, () -> {
			emitFrom(helper, pig);
			helper.assertValueEqual(heard.size(), 1, "vibrations heard at the far mouth");
			helper.assertTrue(heard.getFirst().sourceEntity() == null, "the relayed vibration still names the pig as its source");
		});
		helper.runAfterDelay(2, () -> {
			withRule(helper, RelayFeature.RELAY_WAKES_WARDENS, true, () -> emitFrom(helper, pig));
			helper.assertValueEqual(heard.size(), 2, "vibrations heard at the far mouth");
			helper.assertTrue(heard.get(1).sourceEntity() == pig, "with the warden rule on, the relayed vibration lost its source");
			helper.succeed();
		});
	}

	@GameTest(structure = LONG)
	public void theRelayRuleTurnsItOff(GameTestHelper helper) {
		BlockPos mouth = line(helper, waxed(WeatherState.UNAFFECTED), 20);
		List<GameEvent.Context> heard = listenAt(helper, mouth.east());
		Relays relays = Relays.watch(helper);
		withRule(helper, RelayFeature.RELAY, false, () -> {
			vibrateAtStart(helper, GameEvent.STEP);
			playSoundAtStart(helper);
		});
		helper.assertValueEqual(heard.size(), 0, "vibrations heard with relaying off");
		helper.assertValueEqual(relays.sounds(), 0, "sounds relayed with relaying off");
		helper.succeed();
	}

	@GameTest(structure = LONG)
	public void aSoundAtOneMouthIsPlayedAtTheOther(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 20);
		Relays relays = Relays.watch(helper);
		playSoundAtStart(helper);
		helper.assertValueEqual(relays.sounds(), 1, "sounds relayed");
		helper.succeed();
	}

	@GameTest(structure = LONG)
	public void oxidizedTubesCarryNoteBlockSoundsButNotDoors(GameTestHelper helper) {
		line(helper, waxed(WeatherState.OXIDIZED), 12);
		ServerLevel level = helper.getLevel();
		Vec3 at = helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z)));
		Relays relays = Relays.watch(helper);
		level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
		helper.assertValueEqual(relays.sounds(), 0, "door sounds relayed by oxidized tubes");
		helper.runAfterDelay(1, () -> {
			level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.RECORDS, 1.0F, 1.0F);
			helper.assertValueEqual(relays.sounds(), 1, "note block sounds relayed by oxidized tubes");
			helper.succeed();
		});
	}

	@GameTest(structure = LONG)
	public void aChordAtOneMouthComesOutWhole(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 20);
		Relays relays = Relays.watch(helper);
		Vec3 at = helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z)));
		for (float pitch : new float[] {0.5F, 1.0F, 1.5F}) {
			helper.getLevel().playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.RECORDS, 3.0F, pitch);
		}

		helper.assertValueEqual(relays.sounds(), 3, "notes of a three-note chord heard at the far mouth");
		helper.succeed();
	}

	@GameTest(structure = LONG)
	public void aFootstepDoesNotSwallowABellInTheSameTick(GameTestHelper helper) {
		line(helper, waxed(WeatherState.WEATHERED), 12);
		Relays relays = Relays.watch(helper);
		Vec3 at = helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z)));
		playSoundAtStart(helper);
		helper.getLevel().playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 1.0F);
		vibrateAtStart(helper, GameEvent.STEP);
		vibrateAtStart(helper, GameEvent.NOTE_BLOCK_PLAY);
		helper.assertValueEqual(relays.sounds(), 1, "bell sounds relayed after a door the weathered tube drops");
		helper.assertValueEqual(relays.events(), 1, "note block vibrations relayed after a step the weathered tube drops");
		helper.succeed();
	}

	/** Two sensors on one tube would otherwise set each other off forever. */
	@GameTest(structure = LONG)
	public void sculkClicksAndShrieksAreNotRelayed(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 12);
		Relays relays = Relays.watch(helper);
		vibrateAtStart(helper, GameEvent.SCULK_SENSOR_TENDRILS_CLICKING);
		vibrateAtStart(helper, GameEvent.SHRIEK);
		helper.assertValueEqual(relays.events(), 0, "sculk clicks and shrieks relayed");
		helper.succeed();
	}

	@GameTest(structure = LONG)
	public void sneakingPastAMouthIsQuiet(GameTestHelper helper) {
		line(helper, waxed(WeatherState.UNAFFECTED), 12);
		Relays relays = Relays.watch(helper);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 at = helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z)));
		player.setShiftKeyDown(true);
		helper.getLevel().gameEvent(GameEvent.STEP, at, GameEvent.Context.of(player));
		helper.assertValueEqual(relays.events(), 0, "sneaking steps relayed");
		player.setShiftKeyDown(false);
		helper.getLevel().gameEvent(GameEvent.STEP, at, GameEvent.Context.of(player));
		helper.assertValueEqual(relays.events(), 1, "ordinary steps relayed");
		helper.succeed();
	}

	/** Tubes a player has lived with: aged where they stand, then waxed with honeycomb and scraped back with an axe. */
	@GameTest(structure = LONG)
	public void tubesStillCarryAfterAgingWaxingAndScrapingInPlace(GameTestHelper helper) {
		line(helper, weathering(WeatherState.UNAFFECTED), 12);
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		for (int x = 1; x <= 12; x++) {
			BlockPos pos = helper.absolutePos(new BlockPos(x, Y, Z));
			level.setBlockAndUpdate(pos, WeatheringCopper.getNext(level.getBlockState(pos).getBlock()).orElseThrow()
				.withPropertiesOf(level.getBlockState(pos)));
			use(helper, player, Items.HONEYCOMB, pos);
			helper.assertTrue(level.getBlockState(pos).is(waxed(WeatherState.EXPOSED)), "honeycomb should wax the aged tube at " + x);
		}

		// Using a tool makes a sound and a vibration of its own, so each check waits for the next tick.
		helper.startSequence()
			.thenExecuteAfter(1, () -> assertCarries(helper, "aged and was waxed in place"))
			.thenExecute(() -> {
				for (int x = 1; x <= 12; x++) {
					BlockPos pos = helper.absolutePos(new BlockPos(x, Y, Z));
					use(helper, player, Items.IRON_AXE, pos);
					use(helper, player, Items.IRON_AXE, pos);
					helper.assertTrue(level.getBlockState(pos).is(weathering(WeatherState.UNAFFECTED)), "an axe should take off the wax, then the age, of the tube at " + x);
				}
			})
			.thenExecuteAfter(1, () -> assertCarries(helper, "was scraped back in place"))
			.thenSucceed();
	}

	private static void assertCarries(GameTestHelper helper, String line) {
		Relays relays = Relays.watch(helper);
		vibrateAtStart(helper, GameEvent.STEP);
		playSoundAtStart(helper);
		helper.assertValueEqual(relays.events(), 1, "vibrations relayed by a line that " + line);
		helper.assertValueEqual(relays.sounds(), 1, "sounds relayed by a line that " + line);
	}

	private static void use(GameTestHelper helper, Player player, Item item, BlockPos pos) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
		player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
	}

	private static void playSoundAtStart(GameTestHelper helper) {
		Vec3 at = helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z)));
		helper.getLevel().playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	private static void emitFrom(GameTestHelper helper, Entity source) {
		helper.getLevel().gameEvent(GameEvent.STEP, helper.absoluteVec(Vec3.atCenterOf(new BlockPos(0, Y, Z))), GameEvent.Context.of(source));
	}

	/** Changes a game rule only for the duration of {@code action}, which runs within one tick, so other tests never see it. */
	private static void withRule(GameTestHelper helper, GameRule<Boolean> rule, boolean value, Runnable action) {
		ServerLevel level = helper.getLevel();
		boolean old = level.getGameRules().get(rule);
		level.getGameRules().set(rule, value, level.getServer());
		try {
			action.run();
		} finally {
			level.getGameRules().set(rule, old, level.getServer());
		}
	}

	/** Records every vibration that reaches a 1-block radius around a spot, as a sculk sensor there would hear it. */
	private static List<GameEvent.Context> listenAt(GameTestHelper helper, BlockPos relative) {
		BlockPos pos = helper.absolutePos(relative);
		List<GameEvent.Context> heard = new ArrayList<>();
		GameEventListener listener = new GameEventListener() {
			private final PositionSource source = new BlockPositionSource(pos);

			@Override
			public PositionSource getListenerSource() {
				return this.source;
			}

			@Override
			public int getListenerRadius() {
				return 1;
			}

			@Override
			public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 sourcePosition) {
				heard.add(context);
				return true;
			}
		};
		helper.getLevel().getChunkAt(pos).getListenerRegistry(SectionPos.blockToSectionCoord(pos.getY())).register(listener);
		helper.runBeforeTestEnd(() -> helper.getLevel().getChunkAt(pos).getListenerRegistry(SectionPos.blockToSectionCoord(pos.getY())).unregister(listener));
		return heard;
	}
}
