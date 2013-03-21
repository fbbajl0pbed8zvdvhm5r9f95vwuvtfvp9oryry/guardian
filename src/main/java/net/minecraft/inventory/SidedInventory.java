package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public interface SidedInventory extends Inventory {
    int[] method_5355(int i);

    boolean method_5353(int i, ItemStack stack, int j);

    boolean method_5354(int i, ItemStack stack, int j);
}

