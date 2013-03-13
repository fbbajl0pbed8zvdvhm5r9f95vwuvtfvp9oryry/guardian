package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    private final int weight;

    protected WeightedPressurePlateBlock(int var1, String var2, Material var3, int var4) {
        super(var1, var2, var3);
        this.weight = var4;
    }

    @Override
    protected int method_4736(World var1, int var2, int var3, int var4) {
        int var5 = 0;

        for (ItemEntity var7 : var1.getEntitiesInBox(ItemEntity.class, this.method_4730(var2, var3, var4))) {
            var5 += var7.method_4548().count;
            if (var5 >= this.weight) {
                break;
            }
        }

        if (var5 <= 0) {
            return 0;
        }

        float var8 = (float)Math.min(this.weight, var5) / this.weight;
        return MathHelper.ceil(var8 * 15.0F);
    }

    @Override
    protected int method_4734(int var1) {
        return var1;
    }

    @Override
    protected int method_4735(int var1) {
        return var1;
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }
}

