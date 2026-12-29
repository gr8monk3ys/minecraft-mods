package io.github.gr8monk3ys.stalacpipe.test;

import com.mojang.authlib.GameProfile;
import io.github.gr8monk3ys.stalacpipe.logic.Pitch;
import io.github.gr8monk3ys.stalacpipe.stone.Drips;
import io.github.gr8monk3ys.stalacpipe.stone.Stones;
import io.github.gr8monk3ys.stalacpipe.stone.Striking;
import io.github.gr8monk3ys.stalacpipe.stone.Tunings;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Design spec rules 1 to 7, in a cave 8 wide and 16 high. */
public class StoneGameTests {
	private static final String CAVE = "stalacpipe-test:cave";
	private static final BlockPos ROOF = new BlockPos(4, 14, 4);

	/** A player in the world who writes down the notes the server sends them. */
	private static final class Listener {
		final List<Float> notes = new ArrayList<>();
		final ServerPlayer player;

		Listener(GameTestHelper helper) {
			ServerLevel level = helper.getLevel();
			CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "listener"), false);
			this.player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
			// Other tests ring their own stones close by, so only notes from inside this cave count.
			AABB cave = helper.getBounds();
			Connection connection = new Connection(PacketFlow.SERVERBOUND) {
				@Override
				public void send(Packet<?> packet, @Nullable ChannelFutureListener listener, boolean flush) {
					if (packet instanceof ClientboundSoundPacket sound && sound.getSource() == SoundSource.RECORDS
						&& cave.contains(sound.getX(), sound.getY(), sound.getZ())) {
						Listener.this.notes.add(sound.getPitch());
					}

					super.send(packet, listener, flush);
				}
			};
			new EmbeddedChannel(connection);
			level.getServer().getPlayerList().placeNewPlayer(connection, this.player, cookie);
			this.player.setGameMode(GameType.SURVIVAL);
			this.player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
		}

		void leave(GameTestHelper helper) {
			helper.getLevel().getServer().getPlayerList().remove(this.player);
		}
	}

	private static BlockState stone(Block block, Direction way) {
		return block.defaultBlockState().setValue(SpeleothemBlock.TIP_DIRECTION, way);
	}

	/** Hangs a stone of {@code length} from a block of {@code base} at the roof; returns its root. */
	private static BlockPos hang(GameTestHelper helper, Block block, Block base, int length) {
		helper.setBlock(ROOF, base);
		for (int i = 1; i <= length; i++) {
			helper.setBlock(ROOF.below(i), stone(block, Direction.DOWN));
		}

		return ROOF.below();
	}

	private static InteractionResult use(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos pos) {
		BlockPos at = helper.absolutePos(pos);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
	}

	private static OptionalInt shave(GameTestHelper helper, BlockPos root) {
		return Tunings.shave(helper.getLevel(), helper.absolutePos(root));
	}

	@GameTest(structure = CAVE)
	public void onlyATunedStoneRingsAndFlintTunesIt(GameTestHelper helper) {
		BlockPos root = hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 3);
		Listener listener = new Listener(helper);
		use(helper, listener.player, ItemStack.EMPTY, root.below());
		helper.assertValueEqual(listener.notes.size(), 0, "notes from an untuned stone");

		ItemStack flint = new ItemStack(Items.FLINT, 2);
		List<Float> wanted = new ArrayList<>();
		for (int shave = 0; shave < 4; shave++) {
			// Any block of the stone will do, not just its tip.
			helper.assertTrue(use(helper, listener.player, flint, root.below(shave % 3)).consumesAction(), "the flint did nothing");
			helper.assertValueEqual(shave(helper, root), OptionalInt.of(shave % 3), "shave");
			wanted.add(Pitch.speed(Pitch.note(3, shave % 3)));
		}

		helper.assertValueEqual(flint.getCount(), 2, "flint left");
		use(helper, listener.player, ItemStack.EMPTY, root);
		wanted.add(Pitch.speed(Pitch.note(3, 0)));
		listener.leave(helper);
		helper.assertValueEqual(listener.notes, wanted, "notes heard");
		helper.succeed();
	}

	@GameTest(structure = CAVE)
	public void longerStonesRingLower(GameTestHelper helper) {
		Listener listener = new Listener(helper);
		ServerLevel level = helper.getLevel();
		for (int length = 1; length <= 10; length++) {
			BlockPos root = helper.absolutePos(hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, length));
			Tunings.tune(level, root, 0);
			helper.assertTrue(Striking.strike(level, root, null), "a stone " + length + " long did not ring");
		}

		listener.leave(helper);
		for (int i = 1; i < 8; i++) {
			helper.assertTrue(listener.notes.get(i) < listener.notes.get(i - 1), "notes should fall: " + listener.notes);
		}

		helper.assertValueEqual(listener.notes.get(9), listener.notes.get(7), "past 8 long the note stays");
		helper.succeed();
	}

	@GameTest(structure = CAVE)
	public void stalagmitesAndOtherBlocksCannotBeTuned(GameTestHelper helper) {
		BlockPos floor = new BlockPos(4, 1, 4);
		helper.setBlock(floor, stone(Blocks.POINTED_DRIPSTONE, Direction.UP));
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
		use(helper, player, new ItemStack(Items.FLINT), floor);
		helper.assertTrue(shave(helper, floor).isEmpty(), "a stalagmite was tuned");
		helper.assertTrue(Stones.at(helper.getLevel(), helper.absolutePos(floor.below())) == null, "stone is no speleothem");
		helper.succeed();
	}

	@GameTest(structure = CAVE)
	public void iciclesRingToo(GameTestHelper helper) {
		BlockPos root = helper.absolutePos(hang(helper, Blocks.ICICLE, Blocks.PACKED_ICE, 2));
		Stones.Hanging stone = Stones.at(helper.getLevel(), root);
		helper.assertTrue(stone != null && stone.ice() && stone.length() == 2, "found " + stone);
		Tunings.tune(helper.getLevel(), root, 1);
		helper.assertTrue(Striking.strike(helper.getLevel(), root.below(), null), "an icicle did not ring");
		helper.assertFalse(Drips.isFed(helper.getLevel(), stone), "ice should not drip");
		helper.succeed();
	}

	@GameTest(structure = CAVE, maxTicks = 100)
	public void anArrowRingsAStone(GameTestHelper helper) {
		BlockPos root = hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 4);
		Tunings.tune(helper.getLevel(), helper.absolutePos(root), 0);
		Listener listener = new Listener(helper);
		var arrow = helper.spawn(EntityTypes.ARROW, new Vec3(1.5, 12.5, 4.5));
		arrow.setDeltaMovement(1.5, 0.1, 0.0);
		helper.succeedWhen(() -> {
			helper.assertValueEqual(listener.notes.size(), 1, "notes from one arrow");
			listener.leave(helper);
		});
	}

	/** Water over the ceiling block, a tuned stone under it and a stalagmite on the floor: one drop, one note, at the bottom. */
	@GameTest(structure = CAVE, maxTicks = 100)
	public void aDropRingsTheStalagmiteBelowWhenItLands(GameTestHelper helper) {
		BlockPos root = hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 5);
		ServerLevel level = helper.getLevel();
		Stones.Hanging stone = Stones.at(level, helper.absolutePos(root));
		helper.assertFalse(Drips.release(level, stone, 2), "a dry stone dripped");
		helper.setBlock(ROOF.above(), Blocks.WATER);
		helper.assertFalse(Drips.release(level, stone, 2), "a drop on bare floor should not ring");
		helper.setBlock(new BlockPos(4, 1, 4), stone(Blocks.POINTED_DRIPSTONE, Direction.UP));
		Listener listener = new Listener(helper);
		helper.assertTrue(Drips.release(level, stone, 2), "no drop fell");
		helper.assertValueEqual(listener.notes.size(), 0, "notes before it lands");
		int fall = Pitch.fallTicks(8);
		helper.runAfterDelay(fall - 3, () -> helper.assertValueEqual(listener.notes.size(), 0, "notes while it falls"));
		helper.runAfterDelay(fall + 3, () -> {
			listener.leave(helper);
			helper.assertValueEqual(listener.notes, List.of(Pitch.speed(Pitch.note(5, 2))), "notes once it lands");
			helper.succeed();
		});
	}

	@GameTest(structure = CAVE, maxTicks = 1300)
	public void tunedStonesDripByThemselvesAndUntunedOnesDoNot(GameTestHelper helper) {
		hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 5);
		helper.setBlock(ROOF.above(), Blocks.WATER);
		helper.setBlock(new BlockPos(4, 1, 4), stone(Blocks.POINTED_DRIPSTONE, Direction.UP));
		Listener listener = new Listener(helper);
		helper.runAfterDelay(400, () -> {
			helper.assertValueEqual(listener.notes.size(), 0, "notes from an untuned stone");
			Tunings.tune(helper.getLevel(), helper.absolutePos(ROOF.below()), 0);
			// Once in each of the five intervals of 160 ticks, less one that may still be falling at either end.
			helper.runAfterDelay(800, () -> {
				listener.leave(helper);
				helper.assertTrue(listener.notes.size() >= 4 && listener.notes.size() <= 6, "drips heard: " + listener.notes.size());
				helper.succeed();
			});
		});
	}

	@GameTest(structure = CAVE, environment = "stalacpipe-test:no_drips", maxTicks = 700)
	public void theGameRuleSilencesTheDrips(GameTestHelper helper) {
		hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 5);
		helper.setBlock(ROOF.above(), Blocks.WATER);
		helper.setBlock(new BlockPos(4, 1, 4), stone(Blocks.POINTED_DRIPSTONE, Direction.UP));
		Tunings.tune(helper.getLevel(), helper.absolutePos(ROOF.below()), 0);
		Listener listener = new Listener(helper);
		helper.runAfterDelay(600, () -> {
			listener.leave(helper);
			helper.assertValueEqual(listener.notes.size(), 0, "notes with drips off");
			helper.succeed();
		});
	}

	@GameTest(structure = CAVE)
	public void aTunedStoneStopsGrowing(GameTestHelper helper) {
		BlockPos root = hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 2);
		helper.setBlock(ROOF.above(), Blocks.WATER);
		ServerLevel level = helper.getLevel();
		SpeleothemBlock block = (SpeleothemBlock) Blocks.POINTED_DRIPSTONE;
		BlockPos at = helper.absolutePos(root);
		Tunings.tune(level, at, 0);
		for (int i = 0; i < 40; i++) {
			block.growStalactiteOrStalagmiteIfPossible(level.getBlockState(at), level, at, level.getRandom());
		}

		helper.assertValueEqual(Stones.at(level, at).length(), 2, "length of a tuned stone");
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(4, 1, 4));
		Tunings.forget(level, at);
		for (int i = 0; i < 40; i++) {
			block.growStalactiteOrStalagmiteIfPossible(level.getBlockState(at), level, at, level.getRandom());
		}

		helper.assertTrue(Stones.at(level, at).length() > 2, "an untuned stone should still grow");
		helper.succeed();
	}

	@GameTest(structure = CAVE, maxTicks = 3000)
	public void aBrokenStoneIsForgotten(GameTestHelper helper) {
		BlockPos root = hang(helper, Blocks.POINTED_DRIPSTONE, Blocks.DRIPSTONE_BLOCK, 1);
		Tunings.tune(helper.getLevel(), helper.absolutePos(root), 1);
		helper.setBlock(root, Blocks.AIR);
		helper.succeedWhen(() -> helper.assertTrue(shave(helper, root).isEmpty(), "still remembers a stone that is gone"));
	}
}
