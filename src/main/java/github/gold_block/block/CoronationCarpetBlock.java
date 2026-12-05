package github.gold_block.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class CoronationCarpetBlock extends CarpetBlock {

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty NORTH_EAST = BooleanProperty.create("north_east");
    public static final BooleanProperty NORTH_WEST = BooleanProperty.create("north_west");
    public static final BooleanProperty SOUTH_EAST = BooleanProperty.create("south_east");
    public static final BooleanProperty SOUTH_WEST = BooleanProperty.create("south_west");

    public CoronationCarpetBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
                .setValue(NORTH_EAST, false).setValue(NORTH_WEST, false)
                .setValue(SOUTH_EAST, false).setValue(SOUTH_WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, NORTH_EAST, NORTH_WEST, SOUTH_EAST, SOUTH_WEST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        return updated.isAir() ? updated : withConnections(level, pos, updated);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        refreshCorners(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            refreshCorners(level, pos);
        }
    }

    public static BlockState withConnections(BlockGetter level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        return state
                .setValue(NORTH, level.getBlockState(pos.north()).is(block))
                .setValue(EAST, level.getBlockState(pos.east()).is(block))
                .setValue(SOUTH, level.getBlockState(pos.south()).is(block))
                .setValue(WEST, level.getBlockState(pos.west()).is(block))
                .setValue(NORTH_EAST, level.getBlockState(pos.north().east()).is(block))
                .setValue(NORTH_WEST, level.getBlockState(pos.north().west()).is(block))
                .setValue(SOUTH_EAST, level.getBlockState(pos.south().east()).is(block))
                .setValue(SOUTH_WEST, level.getBlockState(pos.south().west()).is(block));
    }

    private static void refreshCorners(LevelAccessor level, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos target = pos.offset(dx, 0, dz);
                BlockState state = level.getBlockState(target);
                if (state.getBlock() instanceof CoronationCarpetBlock) {
                    BlockState updated = withConnections(level, target, state);
                    if (!updated.equals(state)) {
                        level.setBlock(target, updated, 2);
                    }
                }
            }
        }
    }
}
