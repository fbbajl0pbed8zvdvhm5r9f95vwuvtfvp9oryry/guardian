package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DeadBushBlock extends PlantBlock {
    protected static final Box SHAPE = new Box(0.099999994F, 0.0, 0.099999994F, 0.9F, 0.8F, 0.9F);

    protected DeadBushBlock() {
        super(Material.REPLACEABLE_PLANT);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.WOOD;
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState) {
        return blockState.getBlock() == Blocks.SAND
            || blockState.getBlock() == Blocks.HARDENED_CLAY
            || blockState.getBlock() == Blocks.STAINED_HARDENED_CLAY
            || blockState.getBlock() == Blocks.DIRT;
    }

    @Override
    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return random.nextInt(3);
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.STICK;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, @Nullable ItemStack itemStack
    ) {
        if (!world.isClient && itemStack != null && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.blockMined(this));
            dropItem(world, blockPos, new ItemStack(Blocks.DEADBUSH, 1, 0));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }
}

