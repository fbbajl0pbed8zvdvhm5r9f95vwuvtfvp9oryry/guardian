package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallPlantBlock extends PlantBlock implements Fertilizable {
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.099999994F, 0.0, 0.099999994F, 0.9F, 0.8F, 0.9F);

    protected TallPlantBlock(Material material) {
        super(material);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return world.random.nextInt(8) == 0 ? Items.WHEAT_SEEDS : Items.AIR;
    }

    @Override
    public int getDropCount(BlockState blockState, int i, World world, BlockPos blockPos, Random random) {
        return 1 + random.nextInt(i * 2 + 1);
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
    public boolean canGrow(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        BushBlock bushBlock = (BushBlock)Blocks.TALL_GRASS;
        if (this == Blocks.FERN) {
            bushBlock = (BushBlock)Blocks.LARGE_FERN;
        }

        if (bushBlock.defaultState().getOutlineShape(world, blockPos)) {
            bushBlock.place(world, blockPos, 2);
        }
    }

    @Override
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.XYZ;
    }
}

