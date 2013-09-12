package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    private final int weight;

    protected WeightedPressurePlateBlock(String var1, Material var2, int var3) {
        super(var1, var2);
        this.weight = var3;
    }

    @Override
    protected int calculateOutputSignal(World var1, int var2, int var3, int var4) {
        int var5 = Math.min(var1.getEntitiesOfType(Entity.class, this.getActivationBounds(var2, var3, var4)).size(), this.weight);
        if (var5 <= 0) {
            return 0;
        }

        float var6 = (float)Math.min(this.weight, var5) / this.weight;
        return MathHelper.ceil(var6 * 15.0F);
    }

    @Override
    protected int getOutputSignal(int var1) {
        return var1;
    }

    @Override
    protected int setOutputSignal(int var1) {
        return var1;
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }
}

