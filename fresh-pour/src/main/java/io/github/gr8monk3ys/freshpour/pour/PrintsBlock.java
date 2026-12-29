package io.github.gr8monk3ys.freshpour.pour;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The prints on one block of concrete, as a layer with no thickness lying on it (design spec rules 3 to 5). One of each
 * kind fits, each pointing the way it was made, so a cat's trail can cross a cow's.
 */
public class PrintsBlock extends Block {
	private static final Map<PrintKind, EnumProperty<Heading>> HEADINGS = new EnumMap<>(PrintKind.class);
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

	static {
		for (PrintKind kind : PrintKind.values()) {
			HEADINGS.put(kind, EnumProperty.create(kind.id(), Heading.class));
		}
	}

	public PrintsBlock(BlockBehaviour.Properties properties) {
		super(properties);
		BlockState state = this.stateDefinition.any();
		for (EnumProperty<Heading> heading : HEADINGS.values()) {
			state = state.setValue(heading, Heading.NONE);
		}

		this.registerDefaultState(state);
	}

	public static EnumProperty<Heading> heading(PrintKind kind) {
		return HEADINGS.get(kind);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HEADINGS.values().toArray(EnumProperty[]::new));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).is(Prints.TAKES_PRINTS);
	}

	@Override
	protected BlockState updateShape(
		BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbourState, RandomSource random
	) {
		return direction == Direction.DOWN && !this.canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		for (EnumProperty<Heading> heading : HEADINGS.values()) {
			state = state.setValue(heading, state.getValue(heading).turned(rotation));
		}

		return state;
	}
}
