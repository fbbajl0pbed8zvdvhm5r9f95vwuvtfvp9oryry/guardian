package net.minecraft.inventory.slot;

import javax.annotation.Nullable;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class FurnaceFuelSlot extends InventorySlot {
    public FurnaceFuelSlot(Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
    }

    @Override
    public boolean isItemAllowed(@Nullable ItemStack itemStack) {
        return FurnaceBlockEntity.isFuel(itemStack) || isBucket(itemStack);
    }

    @Override
    public int getMaxStackSize(ItemStack itemStack) {
        return isBucket(itemStack) ? 1 : super.getMaxStackSize(itemStack);
    }

    public static boolean isBucket(ItemStack itemStack) {
        return itemStack != null && itemStack.getItem() != null && itemStack.getItem() == Items.BUCKET;
    }
}

