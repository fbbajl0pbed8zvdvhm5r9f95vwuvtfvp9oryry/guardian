package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class BonusChestFeature extends Feature {
    private final WeightedRandomChestContent[] field_4877;
    private final int maxItemsToGenerate;

    public BonusChestFeature(WeightedRandomChestContent[] var1, int var2) {
        this.field_4877 = var1;
        this.maxItemsToGenerate = var2;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        Block var6;
        while (((var6 = var1.getBlock(var3, var4, var5)).getMaterial() == Material.AIR || var6.getMaterial() == Material.FOLIAGE) && var4 > 1) {
            var4--;
        }

        if (var4 < 1) {
            return false;
        }

        var4++;

        for (int var7 = 0; var7 < 4; var7++) {
            int var8 = var3 + var2.nextInt(4) - var2.nextInt(4);
            int var9 = var4 + var2.nextInt(3) - var2.nextInt(3);
            int var10 = var5 + var2.nextInt(4) - var2.nextInt(4);
            if (var1.isAir(var8, var9, var10) && World.canBuildOnTopOfBlock(var1, var8, var9 - 1, var10)) {
                var1.setBlock(var8, var9, var10, Blocks.CHEST, 0, 2);
                ChestBlockEntity var11 = (ChestBlockEntity)var1.getBlockEntity(var8, var9, var10);
                if (var11 != null && var11 != null) {
                    WeightedRandomChestContent.generateLoot(var2, this.field_4877, var11, this.maxItemsToGenerate);
                }

                if (var1.isAir(var8 - 1, var9, var10) && World.canBuildOnTopOfBlock(var1, var8 - 1, var9 - 1, var10)) {
                    var1.setBlock(var8 - 1, var9, var10, Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(var8 + 1, var9, var10) && World.canBuildOnTopOfBlock(var1, var8 - 1, var9 - 1, var10)) {
                    var1.setBlock(var8 + 1, var9, var10, Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(var8, var9, var10 - 1) && World.canBuildOnTopOfBlock(var1, var8 - 1, var9 - 1, var10)) {
                    var1.setBlock(var8, var9, var10 - 1, Blocks.TORCH, 0, 2);
                }

                if (var1.isAir(var8, var9, var10 + 1) && World.canBuildOnTopOfBlock(var1, var8 - 1, var9 - 1, var10)) {
                    var1.setBlock(var8, var9, var10 + 1, Blocks.TORCH, 0, 2);
                }

                return true;
            }
        }

        return false;
    }
}

