package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_2;
    protected static final VoxelShape[] EAST_SHAPE = new VoxelShape[]{
        Block.block(11.0, 7.0, 6.0, 15.0, 12.0, 10.0), Block.block(9.0, 5.0, 5.0, 15.0, 12.0, 11.0), Block.block(7.0, 3.0, 4.0, 15.0, 12.0, 12.0)
    };
    protected static final VoxelShape[] WEST_SHAPE = new VoxelShape[]{
        Block.block(1.0, 7.0, 6.0, 5.0, 12.0, 10.0), Block.block(1.0, 5.0, 5.0, 7.0, 12.0, 11.0), Block.block(1.0, 3.0, 4.0, 9.0, 12.0, 12.0)
    };
    protected static final VoxelShape[] NORTH_SHAPE = new VoxelShape[]{
        Block.block(6.0, 7.0, 1.0, 10.0, 12.0, 5.0), Block.block(5.0, 5.0, 1.0, 11.0, 12.0, 7.0), Block.block(4.0, 3.0, 1.0, 12.0, 12.0, 9.0)
    };
    protected static final VoxelShape[] SOUTH_SHAPE = new VoxelShape[]{
        Block.block(6.0, 7.0, 11.0, 10.0, 12.0, 15.0), Block.block(5.0, 5.0, 9.0, 11.0, 12.0, 15.0), Block.block(4.0, 3.0, 7.0, 12.0, 12.0, 15.0)
    };

    public CocoaBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(AGE, 0));
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.random.nextInt(5) == 0) {
            int i = blockState.get(AGE);
            if (i < 2) {
                world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.offset(blockState.get(FACING))).getBlock();
        return block == Blocks.JUNGLE_LOG || block == Blocks.JUNGLE_WOOD || block == Blocks.STRIPPED_JUNGLE_LOG;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        int i = blockState.get(AGE);
        switch ((Direction)blockState.get(FACING)) {
            case SOUTH:
                return SOUTH_SHAPE[i];
            case NORTH:
            default:
                return NORTH_SHAPE[i];
            case WEST:
                return WEST_SHAPE[i];
            case EAST:
                return EAST_SHAPE[i];
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        WorldView worldView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState = blockState.set(FACING, direction);
                if (blockState.canSurvive(worldView, blockPos)) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return direction == blockState.get(FACING) && !blockState.canSurvive(worldAccess, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        int j = blockState.get(AGE);
        int k = 1;
        if (j >= 2) {
            k = 3;
        }

        for (int l = 0; l < k; l++) {
            dropItem(world, blockPos, new ItemStack(Items.COCOA_BEANS));
        }
    }

    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.COCOA_BEANS);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) < 2;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        world.setBlockState(blockPos, blockState.set(AGE, blockState.get(AGE) + 1), 2);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AGE);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

