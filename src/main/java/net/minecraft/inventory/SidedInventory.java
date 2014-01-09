package net.minecraft.inventory;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public interface SidedInventory extends Inventory {
    int[] getSlots(Direction direction);

    boolean canPushItem(int i, ItemStack itemStack, Direction direction);

    boolean canPullItem(int i, ItemStack itemStack, Direction direction);
}

