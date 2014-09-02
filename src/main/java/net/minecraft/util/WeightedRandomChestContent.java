package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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

    public static void fillInventory(Random var0, List var1, Inventory var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.method_10887(var0, var1);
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

    public static void fillDispenser(Random var0, List var1, DispenserBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            WeightedRandomChestContent var5 = (WeightedRandomChestContent)Weighting.method_10887(var0, var1);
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

    public static List combineLootTables(List var0, WeightedRandomChestContent... var1) {
        ArrayList var2 = Lists.newArrayList(var0);
        Collections.addAll(var2, var1);
        return var2;
    }
}

