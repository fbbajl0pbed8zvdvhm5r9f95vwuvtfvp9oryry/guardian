package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class LiquidFallFeature extends Feature {
    private Block liquid;

    public LiquidFallFeature(Block var1) {
        this.liquid = var1;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.getBlock(var3, var4 + 1, var5) != Blocks.STONE) {
            return false;
        }

        if (var1.getBlock(var3, var4 - 1, var5) != Blocks.STONE) {
            return false;
        }

        if (var1.getBlock(var3, var4, var5).getMaterial() != Material.AIR && var1.getBlock(var3, var4, var5) != Blocks.STONE) {
            return false;
        }

        int var6 = 0;
        if (var1.getBlock(var3 - 1, var4, var5) == Blocks.STONE) {
            var6++;
        }

        if (var1.getBlock(var3 + 1, var4, var5) == Blocks.STONE) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 - 1) == Blocks.STONE) {
            var6++;
        }

        if (var1.getBlock(var3, var4, var5 + 1) == Blocks.STONE) {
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

        if (var6 == 3 && var7 == 1) {
            var1.setBlockWithMetadata(var3, var4, var5, this.liquid, 0, 2);
            var1.doTicksImmediately = true;
            this.liquid.tick(var1, var3, var4, var5, var2);
            var1.doTicksImmediately = false;
        }

        return true;
    }
}

