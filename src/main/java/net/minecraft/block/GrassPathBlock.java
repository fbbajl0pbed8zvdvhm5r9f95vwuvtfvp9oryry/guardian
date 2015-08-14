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
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setOpacity(255);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        switch (direction) {
            case UP:
                return true;
            case NORTH:
            case SOUTH:
            case WEST:
            case EAST:
                Block block = worldView.getBlockState(blockPos).getBlock();
                return !block.isSolidRender() && block != Blocks.FARMLAND && block != Blocks.GRASS_PATH;
            default:
                return super.shouldRenderFace(worldView, blockPos, direction);
        }
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 0.9375F, blockPos.getZ() + 1);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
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
        if (world.getBlockState(blockPos.up()).getBlock().getMaterial().isSolid()) {
            world.setBlockState(blockPos, Blocks.DIRT.defaultState());
        }
    }
}

