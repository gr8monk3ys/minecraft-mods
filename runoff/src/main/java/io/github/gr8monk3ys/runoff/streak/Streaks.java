package io.github.gr8monk3ys.runoff.streak;

import io.github.gr8monk3ys.runoff.Runoff;
import io.github.gr8monk3ys.runoff.RunoffRules;
import io.github.gr8monk3ys.runoff.logic.Reach;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Rain finds metal in a wall and draws its colour down the face below it (design spec rules 1 to 5). */
public final class Streaks {
	/** How far down a wall from its top rain reaches the metal in it. */
	public static final int DEEPEST = 12;

	/** A metal's streak: what bleeds it, what it draws and what turns it off. */
	public enum Kind {
		COPPER("copper_streaks", "bleeds_green", RunoffRules.COPPER_STREAKS),
		RUST("rust_streaks", "bleeds_rust", RunoffRules.RUST_STREAKS);

		private final Block block;
		private final TagKey<Block> metals;
		private final GameRule<Boolean> rule;

		Kind(String block, String metals, GameRule<Boolean> rule) {
			ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Runoff.id(block));
			this.block = Registry.register(BuiltInRegistries.BLOCK, key, new StreakBlock(
				BlockBehaviour.Properties.of().replaceable().noCollision().instabreak().noOcclusion().noLootTable()
					.sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED).setId(key)));
			this.metals = TagKey.create(Registries.BLOCK, Runoff.id(metals));
			this.rule = rule;
		}

		public Block block() {
			return this.block;
		}

		public boolean bleeds(BlockState state) {
			return state.is(this.metals);
		}
	}

	private Streaks() {
	}

	public static void init() {
		Kind.values();
		UseBlockCallback.EVENT.register(Streaks::onUseBlock);
	}

	private static @Nullable Kind kindOf(BlockState state) {
		for (Kind kind : Kind.values()) {
			if (kind.bleeds(state)) {
				return kind;
			}
		}

		return null;
	}

	/** Rain landed on top of the block at {@code top}: it runs down that column and streaks one wall below any metal in it. */
	public static boolean rain(ServerLevel level, BlockPos top, RandomSource random) {
		BlockPos pos = top;
		Kind kind = null;
		for (int depth = 0; depth < DEEPEST && kind == null; depth++, pos = pos.below()) {
			BlockState state = level.getBlockState(pos);
			if (state.isAir()) {
				return false;
			}

			kind = kindOf(state);
			if (kind != null) {
				break;
			}
		}

		if (kind == null || !level.getGameRules().get(kind.rule)) {
			return false;
		}

		// A column of the same metal streaks the wall under it, not itself.
		while (kind.bleeds(level.getBlockState(pos.below()))) {
			pos = pos.below();
		}

		return grow(level, pos, Direction.Plane.HORIZONTAL.getRandomDirection(random), kind);
	}

	/** Makes the streak under {@code metal}, on its {@code out} side, one block longer, if it isn't full length yet. */
	public static boolean grow(ServerLevel level, BlockPos metal, Direction out, Kind kind) {
		if (!isOpen(level.getBlockState(metal.relative(out)))) {
			return false;
		}

		int reach = Reach.at(metal.getX(), metal.getY(), metal.getZ(), out.get2DDataValue());
		Direction side = out.getOpposite();
		EnumProperty<Flow> property = StreakBlock.SIDES.get(side);
		for (int down = 1; down <= reach; down++) {
			BlockPos pos = metal.relative(out).below(down);
			BlockState state = level.getBlockState(pos);
			boolean same = state.is(kind.block);
			if (!same && !state.isAir() || !StreakBlock.hasWall(level, pos, side)) {
				return false;
			}

			if (same && state.getValue(property) != Flow.NONE) {
				continue;
			}

			level.setBlock(pos, (same ? state : kind.block.defaultBlockState()).setValue(property, Flow.TIP), Block.UPDATE_CLIENTS);
			BlockPos above = pos.above();
			BlockState before = level.getBlockState(above);
			if (down > 1 && before.is(kind.block)) {
				level.setBlock(above, before.setValue(property, Flow.RUN), Block.UPDATE_CLIENTS);
			}

			return true;
		}

		return false;
	}

	/** Nothing in the way of water running down the face: air, or streaks already there. */
	private static boolean isOpen(BlockState state) {
		return state.isAir() || state.getBlock() instanceof StreakBlock;
	}

	/** A brush takes one streak off a wall. */
	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (player.isSpectator() || !player.mayBuild() || !stack.is(Items.BRUSH) || !(state.getBlock() instanceof StreakBlock)) {
			return InteractionResult.PASS;
		}

		Direction clicked = hit.getDirection().getOpposite();
		Direction side = clicked.getAxis().isHorizontal() && state.getValue(StreakBlock.SIDES.get(clicked)) != Flow.NONE
			? clicked
			: Direction.Plane.HORIZONTAL.stream().filter(d -> state.getValue(StreakBlock.SIDES.get(d)) != Flow.NONE).findFirst().orElse(null);
		if (side == null) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			level.setBlockAndUpdate(pos, StreakBlock.without(state, side));
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
			stack.hurtAndBreak(1, player, hand);
		}

		level.playSound(player, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS);
		return InteractionResult.SUCCESS;
	}
}
