package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TallPlantFeature extends Feature {
    private Block plant;
    private int variant;

    public TallPlantFeature(Block var1, int var2) {
        this.plant = var1;
        this.variant = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlock(var3)).getMaterial() == Material.AIR || var4.getMaterial() == Material.LEAVES) && var3.getY() > 0) {
            var3 = var3.down();
        }

        for (int var5 = 0; var5 < 128; var5++) {
            int var6 = var3.getX() + var2.nextInt(8) - var2.nextInt(8);
            int var7 = var3.getY() + var2.nextInt(4) - var2.nextInt(4);
            int var8 = var3.getZ() + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(new BlockPos(var6, var7, var8)) && this.plant.canSurvive(var1, new BlockPos(var6, var7, var8))) {
                var1.setBlockWithMetadata(new BlockPos(var6, var7, var8), this.plant, this.variant, 2);
            }
        }

        return true;
    }
}

