package net.minecraft.inventory.slot;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class FurnaceFuelSlot extends InventorySlot {
    private final FurnaceMenu<?> f_1255758;

    public FurnaceFuelSlot(FurnaceMenu<?> furnaceMenu, Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
        this.f_1255758 = furnaceMenu;
    }

    @Override
    public boolean isItemAllowed(ItemStack itemStack) {
        return this.f_1255758.m_5239256(itemStack) || isBucket(itemStack);
    }

    @Override
    public int getMaxStackSize(ItemStack itemStack) {
        return isBucket(itemStack) ? 1 : super.getMaxStackSize(itemStack);
    }

    public static boolean isBucket(ItemStack itemStack) {
        return itemStack.getItem() == Items.BUCKET;
    }
}

