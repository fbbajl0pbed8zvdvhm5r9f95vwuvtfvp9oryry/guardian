package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class DeadBushBlock extends FlowerBlock {
    protected DeadBushBlock(int var1, int var2) {
        super(var1, var2, Material.REPLACEABLE_PLANT);
        float var3 = 0.4F;
        this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 0.8F, 0.5F + var3);
    }

    @Override
    protected boolean method_283(int var1) {
        return var1 == Block.SAND_BLOCK.id;
    }

    @Override
    public int method_396(int var1, int var2) {
        return this.field_439;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return -1;
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
            this.method_422(var1, var3, var4, var5, new ItemStack(Block.DEADBUSH, 1, var6));
        } else {
            super.method_424(var1, var2, var3, var4, var5, var6);
        }
    }
}

