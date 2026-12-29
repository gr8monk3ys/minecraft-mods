package io.github.gr8monk3ys.rootbridges.bridge;

import io.github.gr8monk3ys.rootbridges.RootBridges;
import io.github.gr8monk3ys.rootbridges.RootBridgesRules;
import io.github.gr8monk3ys.rootbridges.logic.Pace;
import io.github.gr8monk3ys.rootbridges.logic.RootSearch;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** How roots take over bamboo, thicken and mend (design spec rules 1 to 6). */
public final class Bridges {
	private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, RootBridges.id("living_root"));
	public static final Block LIVING_ROOT = Registry.register(
		BuiltInRegistries.BLOCK,
		BLOCK_KEY,
		new LivingRootBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_ROOTS).randomTicks().dynamicShape().setId(BLOCK_KEY))
	);
	private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, RootBridges.id("living_root"));
	public static final Item LIVING_ROOT_ITEM = registerItem();
	/** Vanilla's own sound for placing mangrove roots, by its id. */
	private static final SoundEvent ROOTS_PLACED = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.mangrove_roots.place"));
	/** The longest break, in blocks, that a bridge mends (design spec rule 6). */
	public static final int LONGEST_BREAK = 4;

	private Bridges() {
	}

	public static void init() {
		FlammableBlockRegistry.getDefaultInstance().add(LIVING_ROOT, 5, 20);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> output.insertAfter(Items.MANGROVE_ROOTS, LIVING_ROOT_ITEM));
		UseBlockCallback.EVENT.register(Bridges::onUseBlock);
	}

	/** Bamboo that roots follow. Stripped bamboo is left alone, so builders have a bamboo that stays bamboo. */
	public static boolean isGuide(BlockState state) {
		return state.is(Blocks.BAMBOO_BLOCK);
	}

	private static boolean isWildRoot(BlockState state) {
		return state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.MUDDY_MANGROVE_ROOTS);
	}

	/** Whether the root at {@code pos} still draws on a mangrove with leaves (design spec rule 3). */
	public static boolean isFed(LevelReader level, BlockPos pos) {
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		return RootSearch.reachesLivingTree((x, y, z) -> {
			at.set(x, y, z);
			if (!level.hasChunkAt(at)) {
				return RootSearch.Kind.OTHER;
			}

			BlockState state = level.getBlockState(at);
			if (state.is(LIVING_ROOT) || isWildRoot(state)) {
				return RootSearch.Kind.ROOT;
			}

			if (state.is(Blocks.MANGROVE_LOG) || state.is(Blocks.MANGROVE_WOOD)) {
				return RootSearch.Kind.TRUNK;
			}

			return state.is(Blocks.MANGROVE_LEAVES) ? RootSearch.Kind.LEAVES : RootSearch.Kind.OTHER;
		}, pos.getX(), pos.getY(), pos.getZ());
	}

	/**
	 * The root that could take over the bamboo at {@code pos}, if there is one: a mangrove's own roots, or a living root
	 * that has knitted. Flat bamboo must hang over a gap, and a post must touch a living root, so a bamboo house built
	 * against a mangrove isn't eaten.
	 */
	public static @Nullable BlockPos rootBeside(LevelReader level, BlockPos pos, BlockState guide) {
		boolean post = guide.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
		if (!post && !isOpen(level.getBlockState(pos.below()))) {
			return null;
		}

		for (Direction side : Direction.values()) {
			BlockPos from = pos.relative(side);
			if (!level.hasChunkAt(from)) {
				continue;
			}

			BlockState state = level.getBlockState(from);
			if (state.is(LIVING_ROOT) && state.getValue(LivingRootBlock.AGE) >= LivingRootBlock.KNITTED || !post && isWildRoot(state)) {
				return from;
			}
		}

		return null;
	}

	/** Air or water, with nothing built in it. */
	private static boolean isOpen(BlockState state) {
		return state.isAir() || state.is(Blocks.WATER);
	}

	/** Called on a bamboo block's random tick: the nearest roots may creep over it. */
	public static void tickGuide(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextDouble() >= Pace.chance(Pace.CREEP, level.getGameRules().get(RootBridgesRules.GROWTH_SPEED))) {
			return;
		}

		BlockPos from = rootBeside(level, pos, state);
		if (from != null && isFed(level, from)) {
			takeOver(level, pos, state.getValue(RotatedPillarBlock.AXIS));
		}
	}

	/** Called on a living root's random tick: it thickens, or a thickened one mends the break beside it. */
	public static void tickRoot(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int speed = level.getGameRules().get(RootBridgesRules.GROWTH_SPEED);
		int age = state.getValue(LivingRootBlock.AGE);
		double roll = random.nextDouble();
		if (age < LivingRootBlock.THICK) {
			double chance = Pace.chance(age == LivingRootBlock.THIN ? Pace.KNIT : Pace.THICKEN, speed);
			if (roll < chance && isFed(level, pos)) {
				level.setBlock(pos, state.cycle(LivingRootBlock.AGE), Block.UPDATE_CLIENTS);
				return;
			}
		}

		if (age >= LivingRootBlock.KNITTED && random.nextDouble() < Pace.chance(Pace.MEND, speed)) {
			BlockPos gap = breakBeside(level, pos, state);
			if (gap != null && isFed(level, pos)) {
				takeOver(level, gap, state.getValue(LivingRootBlock.AXIS));
			}
		}
	}

	/** Where a dose of bone meal on a thick root goes: a break beside it, or the next bamboo block. */
	public static @Nullable BlockPos next(LevelReader level, BlockPos pos, BlockState state) {
		BlockPos gap = breakBeside(level, pos, state);
		if (gap != null) {
			return gap;
		}

		for (Direction side : Direction.values()) {
			BlockPos to = pos.relative(side);
			BlockState guide = level.getBlockState(to);
			if (isGuide(guide) && rootBeside(level, to, guide) != null) {
				return to;
			}
		}

		return null;
	}

	/** The open block next to this root, along its own line, if the same line goes on within a few blocks past it. */
	public static @Nullable BlockPos breakBeside(LevelReader level, BlockPos pos, BlockState state) {
		Direction.Axis axis = state.getValue(LivingRootBlock.AXIS);
		for (Direction.AxisDirection way : Direction.AxisDirection.values()) {
			Direction direction = Direction.fromAxisAndDirection(axis, way);
			for (int step = 1; step <= LONGEST_BREAK + 1; step++) {
				BlockPos at = pos.relative(direction, step);
				if (!level.hasChunkAt(at)) {
					break;
				}

				BlockState there = level.getBlockState(at);
				if (isOpen(there)) {
					continue;
				}

				if (step > 1 && (there.is(LIVING_ROOT) && there.getValue(LivingRootBlock.AXIS) == axis || isWildRoot(there))) {
					return pos.relative(direction);
				}

				break;
			}
		}

		return null;
	}

	/** Puts thin roots at {@code pos}, over bamboo or in a break. */
	public static void takeOver(ServerLevel level, BlockPos pos, Direction.Axis axis) {
		BlockState roots = LIVING_ROOT.defaultBlockState()
			.setValue(LivingRootBlock.AGE, LivingRootBlock.THIN)
			.setValue(LivingRootBlock.AXIS, axis)
			.setValue(LivingRootBlock.WATERLOGGED, level.getFluidState(pos).isSourceOfType(Fluids.WATER));
		level.setBlockAndUpdate(pos, roots);
		level.playSound(null, pos, ROOTS_PLACED, SoundSource.BLOCKS, 0.5F, 1.2F);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(roots));
	}

	/** Bone meal on bamboo that roots have reached brings them over it at once (design spec rule 7). */
	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (player.isSpectator() || !player.mayBuild() || !stack.is(Items.BONE_MEAL) || !isGuide(state)) {
			return InteractionResult.PASS;
		}

		BlockPos from = rootBeside(level, pos, state);
		if (from == null || !isFed(level, from)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			takeOver(server, pos, state.getValue(RotatedPillarBlock.AXIS));
			server.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 15);
			stack.consume(1, player);
		}

		return InteractionResult.SUCCESS;
	}

	private static Item registerItem() {
		BlockItem item = new BlockItem(LIVING_ROOT, new Item.Properties().setId(ITEM_KEY).useBlockDescriptionPrefix());
		item.registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, ITEM_KEY, item);
	}
}
