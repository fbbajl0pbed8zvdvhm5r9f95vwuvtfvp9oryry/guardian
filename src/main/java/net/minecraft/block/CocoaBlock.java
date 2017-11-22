package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 2);
    protected static final VoxelShape[] EAST_SHAPE = new VoxelShape[]{
        VoxelShapes.block(0.6875, 0.4375, 0.375, 0.9375, 0.75, 0.625),
        VoxelShapes.block(0.5625, 0.3125, 0.3125, 0.9375, 0.75, 0.6875),
        VoxelShapes.block(0.4375, 0.1875, 0.25, 0.9375, 0.75, 0.75)
    };
    protected static final VoxelShape[] WEST_SHAPE = new VoxelShape[]{
        VoxelShapes.block(0.0625, 0.4375, 0.375, 0.3125, 0.75, 0.625),
        VoxelShapes.block(0.0625, 0.3125, 0.3125, 0.4375, 0.75, 0.6875),
        VoxelShapes.block(0.0625, 0.1875, 0.25, 0.5625, 0.75, 0.75)
    };
    protected static final VoxelShape[] NORTH_SHAPE = new VoxelShape[]{
        VoxelShapes.block(0.375, 0.4375, 0.0625, 0.625, 0.75, 0.3125),
        VoxelShapes.block(0.3125, 0.3125, 0.0625, 0.6875, 0.75, 0.4375),
        VoxelShapes.block(0.25, 0.1875, 0.0625, 0.75, 0.75, 0.5625)
    };
    protected static final VoxelShape[] SOUTH_SHAPE = new VoxelShape[]{
        VoxelShapes.block(0.375, 0.4375, 0.6875, 0.625, 0.75, 0.9375),
        VoxelShapes.block(0.3125, 0.3125, 0.5625, 0.6875, 0.75, 0.9375),
        VoxelShapes.block(0.25, 0.1875, 0.4375, 0.75, 0.75, 0.9375)
    };

    public CocoaBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(AGE, 0));
        this.setTicksRandomly(true);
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
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.offset(blockState.get(FACING))).getBlock();
        return block == Blocks.JUNGLE_LOG || block == Blocks.JUNGLE_WOOD;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState = blockState.set(FACING, direction);
                if (blockState.getOutlineShape(world, blockPos)) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == blockState.get(FACING) && !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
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
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.COCOA_BEANS);
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, AGE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

