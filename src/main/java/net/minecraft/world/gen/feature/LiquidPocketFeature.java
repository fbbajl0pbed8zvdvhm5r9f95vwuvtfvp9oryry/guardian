package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class LiquidPocketFeature extends Feature {
    private int liquidId;
    private boolean canBeExposedToAir = false;

    public LiquidPocketFeature(int var1, boolean var2) {
        this.liquidId = var1;
        this.canBeExposedToAir = var2;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getBlock(var3, var4 + 1, var5) != Block.NETHERRACK.id) {
            return false;
        }

        if (var1.getBlock(var3, var4, var5) != 0 && var1.getBlock(var3, var4, var5) != Block.NETHERRACK.id) {
            return false;
        }

        int var6 = 0;
        if (var1.getBlock(var3 - 1, var4, var5) == Block.NETHERRACK.id) {
            var6++;
        }

        if (var1.getBlock(var3 + 1, var4, var5) == Block.NETHERRACK.id) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 - 1) == Block.NETHERRACK.id) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 + 1) == Block.NETHERRACK.id) {
            var6++;
        }

        if (var1.getBlock(var3, var4 - 1, var5) == Block.NETHERRACK.id) {
            var6++;
        }

        int var7 = 0;
        if (var1.isAir(var3 - 1, var4, var5)) {
            var7++;
        }

        if (var1.isAir(var3 + 1, var4, var5)) {
            var7++;
        }

        if (var1.isAir(var3, var4, var5 - 1)) {
            var7++;
        }

        if (var1.isAir(var3, var4, var5 + 1)) {
            var7++;
        }

        if (var1.isAir(var3, var4 - 1, var5)) {
            var7++;
        }

        if (!this.canBeExposedToAir && var6 == 4 && var7 == 1 || var6 == 5) {
            var1.setBlockWithMetadata(var3, var4, var5, this.liquidId, 0, 4);
            var1.doTicksImmediately = true;
            Block.BY_ID[this.liquidId].tick(var1, var3, var4, var5, var2);
            var1.doTicksImmediately = false;
        }

        return true;
    }
}

