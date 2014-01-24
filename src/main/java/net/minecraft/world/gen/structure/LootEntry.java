package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.WeightedPicker__Entry;

public class LootEntry extends WeightedPicker__Entry {
    private ItemStack item;
    private int minItemChance;
    private int maxItemChance;

    public LootEntry(Item var1, int var2, int var3, int var4, int var5) {
        super(var5);
        this.item = new ItemStack(var1, 1, var2);
        this.minItemChance = var3;
        this.maxItemChance = var4;
    }

    public LootEntry(ItemStack var1, int var2, int var3, int var4) {
        super(var4);
        this.item = var1;
        this.minItemChance = var2;
        this.maxItemChance = var3;
    }

    public static void addLoot(Random var0, LootEntry[] var1, Inventory var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            LootEntry var5 = (LootEntry)WeightedPicker.pick(var0, var1);
            int var6 = var5.minItemChance + var0.nextInt(var5.maxItemChance - var5.minItemChance + 1);
            if (var5.item.getMaxSize() >= var6) {
                ItemStack var9 = var5.item.copy();
                var9.size = var6;
                var2.setItem(var0.nextInt(var2.getSize()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ItemStack var8 = var5.item.copy();
                    var8.size = 1;
                    var2.setItem(var0.nextInt(var2.getSize()), var8);
                }
            }
        }
    }

    public static void addLoot(Random var0, LootEntry[] var1, DispenserBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            LootEntry var5 = (LootEntry)WeightedPicker.pick(var0, var1);
            int var6 = var5.minItemChance + var0.nextInt(var5.maxItemChance - var5.minItemChance + 1);
            if (var5.item.getMaxSize() >= var6) {
                ItemStack var9 = var5.item.copy();
                var9.size = var6;
                var2.setItem(var0.nextInt(var2.getSize()), var9);
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    ItemStack var8 = var5.item.copy();
                    var8.size = 1;
                    var2.setItem(var0.nextInt(var2.getSize()), var8);
                }
            }
        }
    }

    public static LootEntry[] addAll(LootEntry[] var0, LootEntry... var1) {
        LootEntry[] var2 = new LootEntry[var0.length + var1.length];
        int var3 = 0;

        for (int var4 = 0; var4 < var0.length; var4++) {
            var2[var3++] = var0[var4];
        }

        for (LootEntry var7 : var1) {
            var2[var3++] = var7;
        }

        return var2;
    }
}

