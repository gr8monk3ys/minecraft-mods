package io.github.gr8monk3ys.runoff.streak;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Streaks on the walls around one block space, as layers with no thickness (design spec rule 4). Each property names the
 * side the wall is on, so a space in a corner can hold two.
 */
public class StreakBlock extends Block {
	public static final Map<Direction, EnumProperty<Flow>> SIDES = new EnumMap<>(Direction.class);

	static {
		for (Direction side : Direction.Plane.HORIZONTAL) {
			SIDES.put(side, EnumProperty.create(side.getSerializedName(), Flow.class));
		}
	}

	private final Function<BlockState, VoxelShape> shapes;

	public StreakBlock(BlockBehaviour.Properties properties) {
		super(properties);
		BlockState state = this.stateDefinition.any();
		for (EnumProperty<Flow> side : SIDES.values()) {
			state = state.setValue(side, Flow.NONE);
		}

		this.registerDefaultState(state);
		Map<Direction, VoxelShape> walls = Shapes.rotateHorizontal(Block.boxZ(16.0, 0.0, 1.0));
		this.shapes = this.getShapeForEachState(s -> {
			VoxelShape shape = Shapes.empty();
			for (Map.Entry<Direction, EnumProperty<Flow>> side : SIDES.entrySet()) {
				if (s.getValue(side.getValue()) != Flow.NONE) {
					shape = Shapes.or(shape, walls.get(side.getKey()));
				}
			}

			return shape.isEmpty() ? Shapes.block() : shape;
		});
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SIDES.values().toArray(EnumProperty[]::new));
	}

	/** Whether the wall on {@code side} of {@code pos} can carry a streak. */
	public static boolean hasWall(LevelReader level, BlockPos pos, Direction side) {
		BlockPos wall = pos.relative(side);
		return level.getBlockState(wall).isFaceSturdy(level, wall, side.getOpposite());
	}

	/** The state without the streak on {@code side}, or air if that was the last one. */
	public static BlockState without(BlockState state, Direction side) {
		BlockState left = state.setValue(SIDES.get(side), Flow.NONE);
		boolean any = SIDES.values().stream().anyMatch(property -> left.getValue(property) != Flow.NONE);
		return any ? left : Blocks.AIR.defaultBlockState();
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shapes.apply(state);
	}

	@Override
	protected BlockState updateShape(
		BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbourState, RandomSource random
	) {
		EnumProperty<Flow> side = SIDES.get(direction);
		return side != null && state.getValue(side) != Flow.NONE && !hasWall(level, pos, direction) ? without(state, direction) : state;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		BlockState turned = state;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			turned = turned.setValue(SIDES.get(rotation.rotate(side)), state.getValue(SIDES.get(side)));
		}

		return turned;
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		BlockState mirrored = state;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			mirrored = mirrored.setValue(SIDES.get(mirror.mirror(side)), state.getValue(SIDES.get(side)));
		}

		return mirrored;
	}
}
