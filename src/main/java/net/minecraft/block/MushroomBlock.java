package net.minecraft.block;

import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class MushroomBlock extends Block {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty UP = PipeBlock.UP;
    public static final BooleanProperty DOWN = PipeBlock.DOWN;
    private static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = PipeBlock.PROPERTIES_BY_DIRECTION;
    @Nullable
    private final Block plant;

    public MushroomBlock(@Nullable Block block, Block.Properties properties) {
        super(properties);
        this.plant = block;
        this.setDefaultState(this.stateDefinition.any().set(NORTH, true).set(EAST, true).set(SOUTH, true).set(WEST, true).set(UP, true).set(DOWN, true));
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return Math.max(0, random.nextInt(9) - 6);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return this.plant == null ? Items.AIR : this.plant;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return this.defaultState()
            .set(DOWN, this != blockView.getBlockState(blockPos.down()).getBlock())
            .set(UP, this != blockView.getBlockState(blockPos.up()).getBlock())
            .set(NORTH, this != blockView.getBlockState(blockPos.north()).getBlock())
            .set(EAST, this != blockView.getBlockState(blockPos.east()).getBlock())
            .set(SOUTH, this != blockView.getBlockState(blockPos.south()).getBlock())
            .set(WEST, this != blockView.getBlockState(blockPos.west()).getBlock());
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return blockState2.getBlock() == this
            ? blockState.set(PROPERTIES_BY_DIRECTION.get(direction), false)
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.NORTH)), blockState.get(NORTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.SOUTH)), blockState.get(SOUTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.EAST)), blockState.get(EAST))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.WEST)), blockState.get(WEST))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.UP)), blockState.get(UP))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.DOWN)), blockState.get(DOWN));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.NORTH)), blockState.get(NORTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.SOUTH)), blockState.get(SOUTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.EAST)), blockState.get(EAST))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.WEST)), blockState.get(WEST))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.UP)), blockState.get(UP))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.DOWN)), blockState.get(DOWN));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, DOWN, NORTH, EAST, SOUTH, WEST);
    }
}

