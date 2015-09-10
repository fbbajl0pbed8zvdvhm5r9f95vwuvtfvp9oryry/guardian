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
    protected GrassPathBlock() {
        super(Material.DIRT);
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0));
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
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 0.9375F, blockPos.getZ() + 1);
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
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        super.neighborChanged(world, blockPos, blockState, block);
        if (world.getBlockState(blockPos.up()).getMaterial().isSolid()) {
            world.setBlockState(blockPos, Blocks.DIRT.defaultState());
        }
    }
}

