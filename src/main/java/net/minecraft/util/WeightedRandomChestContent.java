package net.minecraft.util;

import java.util.Random;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.Weight;
import net.minecraft.util.collection.Weighting;

public class WeightedRandomChestContent extends Weight {
    private ItemStack content;
    private int min;
    private int max;

    public WeightedRandomChestContent(Item var1, int var2, int var3, int var4, int var5) {
        super(var5);
        this.content = new ItemStack(var1, 1, var2);
        this.min = var3;
        this.max = var4;
    }

    public WeightedRandomChestContent(ItemStack var1, int var2, int var3, int var4) {
        super(var4);
        this.content = var1;
        this.min = var2;
        this.max = var3;
    }

    public static void generateLoot(Random var0, WeightedRandomChestContent[] var1, Inventory var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.getRandom(var0, var1);
            int var6 = var5.min + var0.nextInt(var5.max - var5.min + 1);
            if (var5.content.getMaxCount() >= var6) {
                ItemStack var9 = var5.content.copy();
                var9.count = var6;
                var2.setInvStack(var0.nextInt(var2.getInvSize()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ItemStack var8 = var5.content.copy();
                    var8.count = 1;
                    var2.setInvStack(var0.nextInt(var2.getInvSize()), var8);
                }
            }
        }
    }

    public static void generateLoot(Random var0, WeightedRandomChestContent[] var1, DispenserBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.getRandom(var0, var1);
            int var6 = var5.min + var0.nextInt(var5.max - var5.min + 1);
            if (var5.content.getMaxCount() >= var6) {
                ItemStack var9 = var5.content.copy();
                var9.count = var6;
                var2.setInvStack(var0.nextInt(var2.getInvSize()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ItemStack var8 = var5.content.copy();
                    var8.count = 1;
                    var2.setInvStack(var0.nextInt(var2.getInvSize()), var8);
                }
            }
        }
    }

    public static WeightedRandomChestContent[] union(WeightedRandomChestContent[] var0, WeightedRandomChestContent... var1) {
        WeightedRandomChestContent[] var2 = new WeightedRandomChestContent[var0.length + var1.length];
        int var3 = 0;

        for (int var4 = 0; var4 < var0.length; var4++) {
            var2[var3++] = var0[var4];
        }

        for (WeightedRandomChestContent var7 : var1) {
            var2[var3++] = var7;
        }

        return var2;
    }
}

