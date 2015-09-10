package net.minecraft.block;

import java.util.Random;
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

public class DeadBushBlock extends PlantBlock {
    protected DeadBushBlock() {
        super(Material.REPLACEABLE_PLANT);
        float f = 0.4F;
        this.setShape(new Box(0.5F - f, 0.0, 0.5F - f, 0.5F + f, 0.8F, 0.5F + f));
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.WOOD;
    }

    @Override
    protected boolean canBePlacedOn(Block block) {
        return block == Blocks.SAND || block == Blocks.HARDENED_CLAY || block == Blocks.STAINED_HARDENED_CLAY || block == Blocks.DIRT;
    }

    @Override
    public boolean canBeReplaced(World world, BlockPos blockPos) {
        return true;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return random.nextInt(3);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.STICK;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack != null && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.blockMined(Block.getId(this)));
            dropItem(world, blockPos, new ItemStack(Blocks.DEADBUSH, 1, 0));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }
}

