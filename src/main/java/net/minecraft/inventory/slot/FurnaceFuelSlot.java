package net.minecraft.inventory.slot;

import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class FurnaceFuelSlot extends InventorySlot {
    public FurnaceFuelSlot(Inventory var1, int var2, int var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return FurnaceBlockEntity.isFuel(var1) || this.isBucket(var1);
    }

    @Override
    public int getMaxStackSize(ItemStack var1) {
        return this.isBucket(var1) ? 1 : super.getMaxStackSize(var1);
    }

    private boolean isBucket(ItemStack var1) {
        return var1 != null && var1.getItem() != null && var1.getItem() == Items.BUCKET;
    }
}

