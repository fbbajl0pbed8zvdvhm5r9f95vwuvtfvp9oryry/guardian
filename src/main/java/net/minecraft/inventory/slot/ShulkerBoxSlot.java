package net.minecraft.inventory.slot;

import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ShulkerBoxSlot extends InventorySlot {
    public ShulkerBoxSlot(Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
    }

    @Override
    public boolean isItemAllowed(ItemStack itemStack) {
        return itemStack.getItem() != Item.byBlock(Blocks.SHULKER_BOX);
    }
}

