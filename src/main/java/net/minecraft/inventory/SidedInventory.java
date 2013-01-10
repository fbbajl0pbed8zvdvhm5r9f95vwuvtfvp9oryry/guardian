package net.minecraft.inventory;

public interface SidedInventory extends Inventory {
    int getFirstSlot(int i);

    int getSlotCount(int i);
}

