package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DeadBushBlock extends PlantBlock {
    protected DeadBushBlock() {
        super(Material.REPLACEABLE_PLANT);
        float var1 = 0.4F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return MaterialColor.WOOD;
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.SAND || var1 == Blocks.TERRACOTTA || var1 == Blocks.STAINED_TERRACOTTA || var1 == Blocks.DIRT;
    }

    @Override
    public boolean isReplaceable(World var1, BlockPos var2) {
        return true;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
            onBlockBreak(var1, var3, new ItemStack(Blocks.DEADBUSH, 1, 0));
        } else {
            super.harvest(var1, var2, var3, var4, var5);
        }
    }
}

