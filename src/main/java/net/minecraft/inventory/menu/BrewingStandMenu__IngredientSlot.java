package net.minecraft.inventory.menu;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

class BrewingStandMenu__IngredientSlot extends InventorySlot {
    public BrewingStandMenu__IngredientSlot(BrewingStandMenu var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.patent = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return var1 != null ? Item.BY_ID[var1.id].isPotionIngredient() : false;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }
}

