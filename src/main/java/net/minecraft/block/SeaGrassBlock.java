package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SeaGrassBlock extends PlantBlock implements Fertilizable {
    protected SeaGrassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.isSolid() && blockState.getBlock() != Blocks.MAGMA;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        Block block = worldView.getBlockState(blockPos).getBlock();
        return this.canBePlacedOn(worldView.getBlockState(blockPos2), worldView, blockPos2) && (block == Blocks.WATER || block == this);
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            dropItem(world, blockPos, new ItemStack(this));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = Blocks.TALL_SEAGRASS.defaultState();
        BlockState blockState3 = blockState2.set(BushBlock.HALF, BushBlock.Half.UPPER);
        BlockPos blockPos2 = blockPos.up();
        Block block = world.getBlockState(blockPos2.up()).getBlock();
        if (world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
            world.setBlockState(blockPos, blockState2, 2);
            world.setBlockState(blockPos2, blockState3, 2);
        }
    }
}

