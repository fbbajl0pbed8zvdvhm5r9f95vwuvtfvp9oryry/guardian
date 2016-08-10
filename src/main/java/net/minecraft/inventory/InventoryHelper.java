package net.minecraft.inventory;

import java.util.List;
import net.minecraft.item.ItemStack;

public class InventoryHelper {
    public static ItemStack split(List<ItemStack> list, int i, int j) {
        return i >= 0 && i < list.size() && !list.get(i).isEmpty() && j > 0 ? list.get(i).split(j) : ItemStack.EMPTY;
    }

    public static ItemStack remove(List<ItemStack> list, int i) {
        return i >= 0 && i < list.size() ? list.set(i, ItemStack.EMPTY) : ItemStack.EMPTY;
    }
}

