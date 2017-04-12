package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrassPathBlock extends Block {
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0);

    protected GrassPathBlock() {
        super(Material.DIRT);
        this.setOpacity(255);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        switch (direction) {
            case UP:
                return true;
            case NORTH:
            case SOUTH:
            case WEST:
            case EAST:
                BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
                Block block = blockState2.getBlock();
                return !blockState2.isSolidRender() && block != Blocks.FARMLAND && block != Blocks.GRASS_PATH;
            default:
                return super.shouldRenderFace(blockState, worldView, blockPos, direction);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        this.setDirtIfBlockAbove(world, blockPos);
    }

    private void setDirtIfBlockAbove(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos.up()).getMaterial().isSolid()) {
            world.setBlockState(blockPos, Blocks.DIRT.defaultState());
        }
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT), random, i);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
        this.setDirtIfBlockAbove(world, blockPos);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

