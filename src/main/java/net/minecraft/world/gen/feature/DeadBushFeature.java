package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class DeadBushFeature extends Feature {
    private Block deadBush;

    public DeadBushFeature(Block var1) {
        this.deadBush = var1;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        Block var6;
        while (((var6 = var1.getBlock(var3, var4, var5)).getMaterial() == Material.AIR || var6 == Blocks.LEAVES) && var4 > 0) {
            var4--;
        }

        for (int var7 = 0; var7 < 4; var7++) {
            int var8 = var3 + var2.nextInt(8) - var2.nextInt(8);
            int var9 = var4 + var2.nextInt(4) - var2.nextInt(4);
            int var10 = var5 + var2.nextInt(8) - var2.nextInt(8);
            if (var1.isAir(var8, var9, var10) && this.deadBush.canSurvive(var1, var8, var9, var10)) {
                var1.setBlockWithMetadata(var8, var9, var10, this.deadBush, 0, 2);
            }
        }

        return true;
    }
}

