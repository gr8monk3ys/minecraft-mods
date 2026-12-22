package io.github.gr8monk3ys.earworms.test;

import io.github.gr8monk3ys.earworms.logic.Known;
import io.github.gr8monk3ys.earworms.logic.Memory;
import io.github.gr8monk3ys.earworms.logic.Tune;
import io.github.gr8monk3ys.earworms.song.Ears;
import io.github.gr8monk3ys.earworms.song.Humming;
import io.github.gr8monk3ys.earworms.song.Listening;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Design spec rules 1 to 8. Tests in one batch run side by side, 13 blocks or so apart, and a villager hears note
 * blocks 16 blocks away. Two bands playing at once would mix their notes in a listener's ears, so each test that plays
 * note blocks has an environment of its own (its own batch) and every test uses a tune of its own.
 */
public class SongGameTests {
	private static final BlockPos LISTENER = new BlockPos(4, 1, 5);

	@GameTest(environment = "earworms-test:alone_learning", maxTicks = 400)
	public void aVillagerLearnsATuneHeardThreeTimesThenHumsIt(GameTestHelper helper) {
		Tune tune = Band.tune(0, 4, 7);
		Band.floor(helper);
		Band.build(helper, tune);
		Villager villager = Band.villager(helper, LISTENER);
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		Vec3 stand = helper.absoluteVec(new Vec3(3.5, 1.0, 3.5));
		player.teleportTo(stand.x, stand.y, stand.z);
		int end = Band.play(helper, tune, 2, 3);

		helper.runAfterDelay(end + 30, () -> {
			Memory memory = Ears.memory(villager);
			helper.assertTrue(memory.knows(tune), "the villager should know the tune after three plays: " + memory.known() + ", heard " + memory.heard());
			helper.assertTrue(memory.knowsTuneBy(player.getUUID()), "the player standing by the note blocks should be the tune's writer");
			helper.succeedWhen(() -> helper.assertTrue(Humming.isHumming(villager), "the villager hasn't hummed its new tune yet"));
		});
	}

	@GameTest(environment = "earworms-test:alone_by_hand", maxTicks = 300)
	public void theTuneBelongsToWhoeverHitTheNoteBlocks(GameTestHelper helper) {
		Tune tune = Band.tune(1, 5, 8);
		Band.floor(helper);
		Band.build(helper, tune);
		Villager villager = Band.villager(helper, LISTENER);
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		ServerPlayer friend = helper.makeMockServerPlayerInLevel();
		Vec3 back = helper.absoluteVec(new Vec3(3.5, 1.0, 5.0));
		Vec3 close = helper.absoluteVec(new Vec3(3.5, 1.0, 2.5));
		player.teleportTo(back.x, back.y, back.z);
		friend.teleportTo(close.x, close.y, close.z);
		int end = 0;
		for (int play = 0; play < 3; play++) {
			end = Band.playByHand(helper, tune, 2 + play * Band.PLAY_TICKS, player);
		}

		helper.runAfterDelay(end + 30, () -> {
			Memory memory = Ears.memory(villager);
			helper.assertTrue(memory.knows(tune), "the villager should know the tune: " + memory.known() + ", heard " + memory.heard());
			helper.assertTrue(memory.knowsTuneBy(player.getUUID()), "the player who hit the note blocks should be the tune's writer");
			helper.assertFalse(memory.knowsTuneBy(friend.getUUID()), "a friend standing closer took the credit");
			helper.succeed();
		});
	}

	@GameTest(environment = "earworms-test:alone_two_plays", maxTicks = 200)
	public void twoHearingsAreNotEnough(GameTestHelper helper) {
		Tune tune = Band.tune(2, 6, 9, 14);
		Band.floor(helper);
		Band.build(helper, tune);
		Villager villager = Band.villager(helper, LISTENER);
		int end = Band.play(helper, tune, 2, 2);

		helper.runAfterDelay(end + 30, () -> {
			Memory memory = Ears.memory(villager);
			helper.assertValueEqual(memory.timesHeard(tune), 2, "times heard");
			helper.assertFalse(memory.knows(tune), "two plays shouldn't teach the tune");
			helper.succeed();
		});
	}

	@GameTest(environment = "earworms-test:alone_far", maxTicks = 200)
	public void aVillagerTooFarAwayHearsNothing(GameTestHelper helper) {
		Tune tune = Band.tune(5, 9, 12, 5);
		Band.floor(helper);
		Band.build(helper, tune);
		Villager far = Band.villager(helper, new BlockPos(3, 1, 1 + (int) Listening.RANGE + 4));
		int end = Band.play(helper, tune, 2, 3);

		helper.runAfterDelay(end + 30, () -> {
			Memory memory = Ears.memory(far);
			helper.assertValueEqual(memory.timesHeard(tune), 0, "times heard 20 blocks away");
			helper.assertFalse(memory.knows(tune), "a villager 20 blocks away shouldn't learn the tune");
			helper.succeed();
		});
	}

	@GameTest(environment = "earworms-test:learning_off", maxTicks = 200)
	public void theGameRuleStopsLearning(GameTestHelper helper) {
		Tune tune = Band.tune(12, 16, 19);
		Band.floor(helper);
		Band.build(helper, tune);
		Villager villager = Band.villager(helper, LISTENER);
		int end = Band.play(helper, tune, 2, 3);

		helper.runAfterDelay(end + 30, () -> {
			helper.assertTrue(Ears.memory(villager).isEmpty(), "with earworms:learning off the villager should remember nothing");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void aHumTeachesTheVillagerNextDoorAndATrader(GameTestHelper helper) {
		Tune tune = Band.tune(8, 10, 12, 13);
		UUID writer = UUID.randomUUID();
		Known song = new Known(tune, Optional.of(writer));
		Band.floor(helper);
		Villager hummer = Band.villager(helper, new BlockPos(2, 1, 2));
		Memory memory = new Memory();
		memory.learn(tune, song.writer());
		Ears.set(hummer, memory);
		Villager neighbour = Band.villager(helper, new BlockPos(5, 1, 2));
		WanderingTrader trader = helper.spawn(EntityTypes.WANDERING_TRADER, new BlockPos(2, 1, 5));
		trader.setNoAi(true);

		int gap = tune.pitches().size() * Humming.NOTE_TICKS + 10;
		for (int i = 0; i < 3; i++) {
			helper.runAfterDelay(1 + i * gap, () -> Humming.start(hummer, song));
		}

		helper.runAfterDelay(1 + 3 * gap, () -> {
			helper.assertTrue(Ears.memory(neighbour).knowsTuneBy(writer), "the neighbour should know the tune, with its writer: " + Ears.memory(neighbour).known());
			helper.assertTrue(Ears.memory(trader).knowsTuneBy(writer), "the wandering trader should know the tune too: " + Ears.memory(trader).known());
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void aHumDoesNotCarryFar(GameTestHelper helper) {
		Tune tune = Band.tune(1, 3, 5, 3, 1);
		Known song = new Known(tune, Optional.empty());
		Band.floor(helper);
		Villager hummer = Band.villager(helper, new BlockPos(1, 1, 1));
		Memory memory = new Memory();
		memory.learn(tune);
		Ears.set(hummer, memory);
		Villager far = Band.villager(helper, new BlockPos(1, 1, 1 + (int) Humming.RANGE + 4));

		int gap = tune.pitches().size() * Humming.NOTE_TICKS + 10;
		for (int i = 0; i < 3; i++) {
			helper.runAfterDelay(1 + i * gap, () -> Humming.start(hummer, song));
		}

		helper.runAfterDelay(1 + 3 * gap, () -> {
			helper.assertValueEqual(Ears.memory(far).timesHeard(tune), 0, "times heard 12 blocks from the hum");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 200)
	public void asleepOrTradingAVillagerDoesNotHum(GameTestHelper helper) {
		Tune tune = Band.tune(6, 11, 15, 22);
		Memory memory = new Memory();
		memory.learn(tune);
		Band.floor(helper);
		Villager sleeper = Band.villager(helper, new BlockPos(2, 1, 2));
		Villager trader = Band.villager(helper, new BlockPos(5, 1, 5));
		for (Villager villager : List.of(sleeper, trader)) {
			Ears.set(villager, memory);
			Humming.soon(villager, helper.getLevel().getGameTime());
		}

		// Without a bed under it, a sleeping villager wakes on its next tick.
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.BED.pick(DyeColor.RED));
		sleeper.startSleeping(helper.absolutePos(new BlockPos(2, 1, 2)));
		trader.setTradingPlayer(helper.makeMockServerPlayerInLevel());
		// A hum that was due starts within 140 ticks, and startHums looks once a second.
		helper.onEachTick(() -> {
			helper.assertTrue(sleeper.isSleeping(), "the sleeper woke up");
			helper.assertFalse(Humming.isHumming(sleeper), "a sleeping villager hummed");
			helper.assertFalse(Humming.isHumming(trader), "a villager hummed while trading");
		});
		helper.runAfterDelay(170, () -> {
			trader.setTradingPlayer(null);
			helper.succeed();
		});
	}

	@GameTest
	public void aVillagerWhoKnowsYourTuneGivesYouADiscount(GameTestHelper helper) {
		Villager villager = Band.villager(helper, LISTENER);
		MerchantOffers offers = new MerchantOffers();
		offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(Items.BREAD), 12, 1, 0.05F));
		villager.setOffers(offers);
		ServerPlayer writer = helper.makeMockServerPlayerInLevel();
		ServerPlayer stranger = helper.makeMockServerPlayerInLevel();
		Memory memory = new Memory();
		memory.learn(Band.tune(3, 3, 10), Optional.of(writer.getUUID()));
		Ears.set(villager, memory);

		villager.setTradingPlayer(writer);
		villager.postDataManipulated();
		helper.assertValueEqual(villager.getOffers().getFirst().getCostA().getCount(), 18, "emeralds for the writer (10% off 20)");

		villager.setTradingPlayer(stranger);
		villager.postDataManipulated();
		helper.assertValueEqual(villager.getOffers().getFirst().getCostA().getCount(), 20, "emeralds for someone else");
		villager.setTradingPlayer(null);
		helper.succeed();
	}

	@GameTest
	public void aCuredZombieVillagerStillKnowsItsTunes(GameTestHelper helper) {
		Tune tune = Band.tune(24, 0, 24);
		Villager villager = Band.villager(helper, LISTENER);
		Memory memory = new Memory();
		memory.learn(tune);
		memory.hear(Band.tune(1, 1, 1));
		Ears.set(villager, memory);

		ZombieVillager zombie = villager.convertTo(EntityTypes.ZOMBIE_VILLAGER, ConversionParams.single(villager, true, true), z -> { });
		helper.assertTrue(zombie != null, "the villager should have turned into a zombie villager");
		helper.assertTrue(Ears.memory(zombie).knows(tune), "the zombie villager should keep the tune");
		Villager cured = zombie.convertTo(EntityTypes.VILLAGER, ConversionParams.single(zombie, true, true), v -> { });
		helper.assertTrue(cured != null, "the zombie villager should have turned back");
		helper.assertTrue(Ears.memory(cured).knows(tune), "the cured villager should still know the tune");
		helper.assertValueEqual(Ears.memory(cured).timesHeard(Band.tune(1, 1, 1)), 1, "half-learned tunes are kept too");
		helper.succeed();
	}

	@GameTest
	public void memoriesSaveAndLoadTheSame(GameTestHelper helper) {
		Memory memory = new Memory();
		memory.learn(Band.tune(0, 1, 2, 3), Optional.of(UUID.randomUUID()));
		memory.learn(Band.tune(4, 5, 6));
		memory.hear(Band.tune(7, 8, 9), Optional.of(UUID.randomUUID()));
		Villager villager = Band.villager(helper, LISTENER);
		Ears.set(villager, memory);
		Ears.Saved saved = villager.getAttached(Ears.MEMORY);

		Tag tag = Ears.Saved.CODEC.encodeStart(NbtOps.INSTANCE, saved).getOrThrow();
		Ears.Saved loaded = Ears.Saved.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
		helper.assertValueEqual(loaded, saved, "memory after a save and load");
		helper.succeed();
	}
}
