package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public interface SidedInventory extends Inventory {
    int[] getSlots(int i);

    boolean canPushItem(int i, ItemStack itemStack, int j);

    boolean canPullItem(int i, ItemStack itemStack, int j);
}

