package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    private final boolean lit;

    public RedstoneLampBlock(boolean bl) {
        super(Material.REDSTONE_LAMP);
        this.lit = bl;
        if (bl) {
            this.setLight(1.0F);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            if (this.lit && !world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, Blocks.REDSTONE_LAMP.defaultState(), 2);
            } else if (!this.lit && world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, Blocks.LIT_REDSTONE_LAMP.defaultState(), 2);
            }
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            if (this.lit && !world.hasNeighborSignal(blockPos)) {
                world.scheduleTick(blockPos, this, 4);
            } else if (!this.lit && world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, Blocks.LIT_REDSTONE_LAMP.defaultState(), 2);
            }
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (this.lit && !world.hasNeighborSignal(blockPos)) {
                world.setBlockState(blockPos, Blocks.REDSTONE_LAMP.defaultState(), 2);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return Item.byBlock(Blocks.REDSTONE_LAMP);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(Blocks.REDSTONE_LAMP);
    }
}

