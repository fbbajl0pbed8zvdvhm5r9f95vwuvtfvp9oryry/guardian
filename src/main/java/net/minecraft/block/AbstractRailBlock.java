package net.minecraft.block;

import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.state.property.Property;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected static final VoxelShape FLAT_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    protected static final VoxelShape ASCENDING_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private final boolean alwaysStraight;

    public static boolean isRail(World world, BlockPos blockPos) {
        return isRail(world.getBlockState(blockPos));
    }

    public static boolean isRail(BlockState blockState) {
        return blockState.is(BlockTags.RAILS);
    }

    protected AbstractRailBlock(boolean bl, Block.Properties properties) {
        super(properties);
        this.alwaysStraight = bl;
    }

    public boolean isAlwaysStraight() {
        return this.alwaysStraight;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        RailShape railShape = blockState.getBlock() == this ? blockState.get(this.getShapeProperty()) : null;
        return railShape != null && railShape.isAscending() ? ASCENDING_SHAPE : FLAT_SHAPE;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        return worldView.getBlockState(blockPos2).isFullBlock(worldView, blockPos2);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (!world.isClient) {
                blockState = this.updateShape(world, blockPos, blockState, true);
                if (this.alwaysStraight) {
                    blockState.neighborChanged(world, blockPos, this, blockPos);
                }
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            RailShape railShape = blockState.get(this.getShapeProperty());
            boolean bl = false;
            BlockPos blockPos3 = blockPos.down();
            if (!world.getBlockState(blockPos3).isFullBlock(world, blockPos3)) {
                bl = true;
            }

            BlockPos blockPos4 = blockPos.east();
            if (railShape == RailShape.ASCENDING_EAST && !world.getBlockState(blockPos4).isFullBlock(world, blockPos4)) {
                bl = true;
            } else {
                BlockPos blockPos5 = blockPos.west();
                if (railShape == RailShape.ASCENDING_WEST && !world.getBlockState(blockPos5).isFullBlock(world, blockPos5)) {
                    bl = true;
                } else {
                    BlockPos blockPos6 = blockPos.north();
                    if (railShape == RailShape.ASCENDING_NORTH && !world.getBlockState(blockPos6).isFullBlock(world, blockPos6)) {
                        bl = true;
                    } else {
                        BlockPos blockPos7 = blockPos.south();
                        if (railShape == RailShape.ASCENDING_SOUTH && !world.getBlockState(blockPos7).isFullBlock(world, blockPos7)) {
                            bl = true;
                        }
                    }
                }
            }

            if (bl && !world.isAir(blockPos)) {
                dropItems(blockState, world, blockPos);
                world.removeBlock(blockPos);
            } else {
                this.updateState(blockState, world, blockPos, block);
            }
        }
    }

    protected void updateState(BlockState blockState, World world, BlockPos blockPos, Block block) {
    }

    protected BlockState updateShape(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return world.isClient ? blockState : new RailNode(world, blockPos, blockState).updateState(world.hasNeighborSignal(blockPos), bl).getState();
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.NORMAL;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl) {
            super.onRemoved(blockState, world, blockPos, blockState2, bl);
            if (blockState.get(this.getShapeProperty()).isAscending()) {
                world.updateNeighbors(blockPos.up(), this);
            }

            if (this.alwaysStraight) {
                world.updateNeighbors(blockPos, this);
                world.updateNeighbors(blockPos.down(), this);
            }
        }
    }

    public abstract Property<RailShape> getShapeProperty();
}

