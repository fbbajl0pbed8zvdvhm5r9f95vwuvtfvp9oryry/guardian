package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    private final int weight;

    protected WeightedPressurePlateBlock(String var1, Material var2, int var3) {
        super(var1, var2);
        this.weight = var3;
    }

    @Override
    protected int calculateOutputSignal(World var1, BlockPos var2) {
        int var3 = Math.min(var1.getEntitiesOfType(Entity.class, this.getActivationBounds(var2)).size(), this.weight);
        if (var3 <= 0) {
            return 0;
        }

        float var4 = (float)Math.min(this.weight, var3) / this.weight;
        return MathHelper.ceil(var4 * 15.0F);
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

