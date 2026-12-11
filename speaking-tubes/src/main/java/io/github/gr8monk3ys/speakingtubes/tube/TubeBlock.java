package io.github.gr8monk3ys.speakingtubes.tube;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.gr8monk3ys.speakingtubes.network.TubeAge;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A copper tube. It connects on all six sides to neighbouring tubes, like a pipe; a tube with at most one connection
 * is a mouth. Waxed tubes are this class; tubes that still age are {@link WeatheringTubeBlock}.
 */
public class TubeBlock extends Block implements EntityBlock {
	public static final MapCodec<TubeBlock> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(WeatherState.CODEC.fieldOf("weathering_state").forGetter(TubeBlock::weatherState), propertiesCodec())
			.apply(instance, TubeBlock::new)
	);
	private static final Map<Direction, BooleanProperty> CONNECTIONS = PipeBlock.PROPERTY_BY_DIRECTION;
	private static final double WIDTH = 6.0;

	private final WeatherState weatherState;
	private final Function<BlockState, VoxelShape> shapes;

	public TubeBlock(WeatherState weatherState, Properties properties) {
		super(properties);
		this.weatherState = weatherState;
		BlockState state = this.stateDefinition.any();
		for (BooleanProperty connection : CONNECTIONS.values()) {
			state = state.setValue(connection, false);
		}

		this.registerDefaultState(state);
		VoxelShape core = Block.cube(WIDTH);
		Map<Direction, VoxelShape> arms = Shapes.rotateAll(Block.boxZ(WIDTH, 0.0, 8.0));
		this.shapes = this.getShapeForEachState(s -> {
			VoxelShape shape = core;
			for (Map.Entry<Direction, BooleanProperty> entry : CONNECTIONS.entrySet()) {
				if (s.getValue(entry.getValue())) {
					shape = Shapes.or(shape, arms.get(entry.getKey()));
				}
			}

			return shape;
		});
	}

	@Override
	protected MapCodec<? extends TubeBlock> codec() {
		return CODEC;
	}

	public WeatherState weatherState() {
		return this.weatherState;
	}

	public TubeAge age() {
		return ageOf(this.weatherState);
	}

	public static TubeAge ageOf(WeatherState weatherState) {
		return switch (weatherState) {
			case UNAFFECTED -> TubeAge.COPPER;
			case EXPOSED -> TubeAge.EXPOSED;
			case WEATHERED -> TubeAge.WEATHERED;
			case OXIDIZED -> TubeAge.OXIDIZED;
		};
	}

	public static boolean isConnected(BlockState state, Direction direction) {
		return state.getValue(CONNECTIONS.get(direction));
	}

	/** At most one connection: an end of a line, or a lone tube. */
	public static boolean isMouth(BlockState state) {
		int connections = 0;
		for (BooleanProperty connection : CONNECTIONS.values()) {
			if (state.getValue(connection) && ++connections > 1) {
				return false;
			}
		}

		return true;
	}

	/** This tube's state with each side connected exactly where a tube is next to it. */
	public static BlockState withConnections(BlockState state, BlockGetter level, BlockPos pos) {
		for (Map.Entry<Direction, BooleanProperty> entry : CONNECTIONS.entrySet()) {
			state = state.setValue(entry.getValue(), level.getBlockState(pos.relative(entry.getKey())).getBlock() instanceof TubeBlock);
		}

		return state;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONNECTIONS.values().toArray(BooleanProperty[]::new));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return withConnections(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
	}

	@Override
	protected BlockState updateShape(
		BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos,
		BlockState neighbourState, RandomSource random
	) {
		return state.setValue(CONNECTIONS.get(direction), neighbourState.getBlock() instanceof TubeBlock);
	}

	/** Tubes placed by commands, structures or other mods arrive unconnected, so they connect themselves here. */
	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		BlockState connected = withConnections(state, level, pos);
		if (connected != state && !level.isClientSide()) {
			level.setBlock(pos, connected, Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shapes.apply(state);
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TubeBlockEntity(pos, state);
	}
}
