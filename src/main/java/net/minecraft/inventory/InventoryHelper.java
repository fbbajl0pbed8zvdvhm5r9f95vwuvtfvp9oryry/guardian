package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;

public class InventoryHelper {
    @Nullable
    public static ItemStack split(ItemStack[] itemStacks, int i, int j) {
        if (i >= 0 && i < itemStacks.length && itemStacks[i] != null && j > 0) {
            ItemStack itemStack = itemStacks[i].split(j);
            if (itemStacks[i].size == 0) {
                itemStacks[i] = null;
            }

            return itemStack;
        } else {
            return null;
        }
    }

    @Nullable
    public static ItemStack remove(ItemStack[] itemStacks, int i) {
        if (i >= 0 && i < itemStacks.length) {
            ItemStack itemStack = itemStacks[i];
            itemStacks[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }
}

