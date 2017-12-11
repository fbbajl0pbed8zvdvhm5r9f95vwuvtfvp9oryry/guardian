package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public interface SidedInventory extends Inventory {
    int[] getSlots(Direction direction);

    boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction);

    boolean canPullItem(int i, ItemStack itemStack, Direction direction);
}

