package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.WeightedPicker__Entry;

public class LootEntry extends WeightedPicker__Entry {
    private int item;
    private int itemMetadata;
    private int minItemChance;
    private int maxItemChance;

    public LootEntry(int var1, int var2, int var3, int var4, int var5) {
        super(var5);
        this.item = var1;
        this.itemMetadata = var2;
        this.minItemChance = var3;
        this.maxItemChance = var4;
    }

    public static void addLoot(Random var0, LootEntry[] var1, ChestBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            LootEntry var5 = (LootEntry)WeightedPicker.pick(var0, var1);
            int var6 = var5.minItemChance + var0.nextInt(var5.maxItemChance - var5.minItemChance + 1);
            if (Item.BY_ID[var5.item].getMaxStackSize() >= var6) {
                var2.setItem(var0.nextInt(var2.getSize()), new ItemStack(var5.item, var6, var5.itemMetadata));
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    var2.setItem(var0.nextInt(var2.getSize()), new ItemStack(var5.item, 1, var5.itemMetadata));
                }
            }
        }
    }

    public static void addLoot(Random var0, LootEntry[] var1, DispenserBlockEntity var2, int var3) {
        for (int var4 = 0; var4 < var3; var4++) {
            LootEntry var5 = (LootEntry)WeightedPicker.pick(var0, var1);
            int var6 = var5.minItemChance + var0.nextInt(var5.maxItemChance - var5.minItemChance + 1);
            if (Item.BY_ID[var5.item].getMaxStackSize() >= var6) {
                var2.setItem(var0.nextInt(var2.getSize()), new ItemStack(var5.item, var6, var5.itemMetadata));
            } else {
                for (int var7 = 0; var7 < var6; var7++) {
                    var2.setItem(var0.nextInt(var2.getSize()), new ItemStack(var5.item, 1, var5.itemMetadata));
                }
            }
        }
    }
}

