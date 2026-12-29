package io.github.gr8monk3ys.rootbridges.bridge;

import io.github.gr8monk3ys.rootbridges.logic.Footing;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * One block of a living bridge (design spec rules 4 to 7). Laid flat, its top is level with the bamboo it grew over;
 * upright, it is a post. Thin roots hold only small animals, so whether one stands or falls depends on who asks.
 */
public class LivingRootBlock extends Block implements BonemealableBlock, SimpleWaterloggedBlock {
	public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final int THIN = 0;
	public static final int KNITTED = 1;
	public static final int THICK = 2;

	/** How deep the mat is at each age, in pixels from the top, and how far a post reaches from its middle. */
	private static final int[] DEPTH = {2, 5, 8};
	private static final int[] REACH = {2, 4, 6};

	private final Function<BlockState, VoxelShape> shapes;

	public LivingRootBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, THICK).setValue(AXIS, Direction.Axis.X).setValue(WATERLOGGED, false));
		this.shapes = this.getShapeForEachState(LivingRootBlock::shapeOf);
	}

	private static VoxelShape shapeOf(BlockState state) {
		int age = state.getValue(AGE);
		if (state.getValue(AXIS) == Direction.Axis.Y) {
			return Block.box(8 - REACH[age], 0, 8 - REACH[age], 8 + REACH[age], 16, 8 + REACH[age]);
		}

		return Block.box(0, 16 - DEPTH[age], 0, 16, 16, 16);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, AXIS, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
			.setValue(AXIS, context.getClickedFace().getAxis())
			.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
	}

	@Override
	protected BlockState updateShape(
		BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbourState, RandomSource random
	) {
		if (state.getValue(WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		return state;
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shapes.apply(state);
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (state.getValue(AGE) == THIN && context instanceof EntityCollisionContext entityContext) {
			Entity entity = entityContext.getEntity();
			if (entity != null && !Footing.thinRootsHold(entity.getBbWidth(), entity.getBbHeight())) {
				return Shapes.empty();
			}
		}

		return this.shapes.apply(state);
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return state.getFluidState().isEmpty();
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return RotatedPillarBlock.rotatePillar(state, rotation);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Bridges.tickRoot(state, level, pos, random);
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(AGE) < THICK || Bridges.next(level, pos, state) != null;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return Bridges.isFed(level, pos);
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		if (state.getValue(AGE) < THICK) {
			level.setBlock(pos, state.cycle(AGE), Block.UPDATE_CLIENTS);
			return;
		}

		BlockPos next = Bridges.next(level, pos, state);
		if (next != null) {
			Bridges.takeOver(level, next, state.getValue(AXIS));
		}
	}
}
