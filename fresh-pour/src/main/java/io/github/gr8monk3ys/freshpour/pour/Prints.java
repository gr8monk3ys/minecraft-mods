package io.github.gr8monk3ys.freshpour.pour;

import io.github.gr8monk3ys.freshpour.FreshPour;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

/** Leaves prints in wet concrete (design spec rules 2 to 4). */
public final class Prints {
	/** Blocks that hold prints: every concrete. */
	public static final TagKey<Block> TAKES_PRINTS = TagKey.create(Registries.BLOCK, FreshPour.id("takes_prints"));
	private static final ResourceKey<Block> KEY = ResourceKey.create(Registries.BLOCK, FreshPour.id("prints"));
	public static final Block PRINTS = Registry.register(BuiltInRegistries.BLOCK, KEY, new PrintsBlock(
		BlockBehaviour.Properties.of().replaceable().noCollision().instabreak().noOcclusion().noLootTable()
			.sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED).setId(KEY)));
	/** Vanilla's own sound for stepping on mud, by its id. */
	private static final SoundEvent SQUELCH = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.mud.step"));

	private Prints() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(Prints::onUseBlock);
	}

	/** Called whenever something stands or walks on a block. Sneaking leaves nothing. */
	public static void step(ServerLevel level, BlockPos pos, Entity entity) {
		if (!WetConcrete.isWet(level, pos) || entity.isSteppingCarefully()) {
			return;
		}

		PrintKind kind = PrintKind.of(entity);
		if (kind != null) {
			leave(level, pos, kind, entity.getDirection());
		}
	}

	/** Adds one kind of print on top of {@code concrete}, unless that kind is there already or something is in the way. */
	public static boolean leave(ServerLevel level, BlockPos concrete, PrintKind kind, Direction way) {
		BlockPos above = concrete.above();
		BlockState there = level.getBlockState(above);
		if (!there.isAir() && !there.is(PRINTS) || !level.getBlockState(concrete).is(TAKES_PRINTS)) {
			return false;
		}

		BlockState prints = there.is(PRINTS) ? there : PRINTS.defaultBlockState();
		EnumProperty<Heading> heading = PrintsBlock.heading(kind);
		if (prints.getValue(heading) != Heading.NONE) {
			return false;
		}

		level.setBlock(above, prints.setValue(heading, Heading.of(way)), Block.UPDATE_ALL);
		level.playSound(null, above, SQUELCH, SoundSource.BLOCKS, 0.6F, 0.9F + level.getRandom().nextFloat() * 0.2F);
		return true;
	}

	/** An empty hand pressed on wet concrete leaves a handprint. */
	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator() || !player.mayBuild() || hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()
			|| !(level instanceof ServerLevel server)) {
			return InteractionResult.PASS;
		}

		// With prints there already the crosshair is on them, not on the concrete.
		BlockPos pos = level.getBlockState(hit.getBlockPos()).is(PRINTS) ? hit.getBlockPos().below() : hit.getBlockPos();
		if (hit.getDirection() != Direction.UP || !WetConcrete.isWet(server, pos)) {
			return InteractionResult.PASS;
		}

		return leave(server, pos, PrintKind.HAND, player.getDirection()) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
	}
}
