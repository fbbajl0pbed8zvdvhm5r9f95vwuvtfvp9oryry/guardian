package net.minecraft.util;

import java.util.Random;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.Weight;
import net.minecraft.util.collection.Weighting;

public class WeightedRandomChestContent extends Weight {
    private int field_23085;
    private int field_23086;
    private int min;
    private int max;

    public WeightedRandomChestContent(int var1, int var2, int var3, int var4, int var5) {
        super(var5);
        this.field_23085 = var1;
        this.field_23086 = var2;
        this.min = var3;
        this.max = var4;
    }

    public static void method_2379(Random var0, WeightedRandomChestContent[] var1, ChestBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.getRandom(var0, var1);
            int var6 = var5.min + var0.nextInt(var5.max - var5.min + 1);
            if (Item.ITEMS[var5.field_23085].getMaxCount() >= var6) {
                var2.setInvStack(var0.nextInt(var2.getInvSize()), new ItemStack(var5.field_23085, var6, var5.field_23086));
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    var2.setInvStack(var0.nextInt(var2.getInvSize()), new ItemStack(var5.field_23085, 1, var5.field_23086));
                }
            }
        }
    }

    public static void generateLoot(Random var0, WeightedRandomChestContent[] var1, DispenserBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.getRandom(var0, var1);
            int var6 = var5.min + var0.nextInt(var5.max - var5.min + 1);
            if (Item.ITEMS[var5.field_23085].getMaxCount() >= var6) {
                var2.setInvStack(var0.nextInt(var2.getInvSize()), new ItemStack(var5.field_23085, var6, var5.field_23086));
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    var2.setInvStack(var0.nextInt(var2.getInvSize()), new ItemStack(var5.field_23085, 1, var5.field_23086));
                }
            }
        }
    }
}

