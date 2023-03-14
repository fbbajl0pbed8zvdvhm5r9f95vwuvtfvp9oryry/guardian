package net.minecraft.world.ticks;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public interface ContainerSingleItem extends Container {
    /**
     * Returns the number of slots in the inventory.
     */
    @Override
    default int getContainerSize() {
        return 1;
    }

    @Override
    default boolean isEmpty() {
        return this.getFirstItem().isEmpty();
    }

    @Override
    default void clearContent() {
        this.removeFirstItem();
    }

    default ItemStack getFirstItem() {
        return this.getItem(0);
    }

    default ItemStack removeFirstItem() {
        return this.removeItemNoUpdate(0);
    }

    default void setFirstItem(ItemStack item) {
        this.setItem(0, item);
    }

    /**
     * Removes a stack from the given slot and returns it.
     */
    @Override
    default ItemStack removeItemNoUpdate(int slot) {
        return this.removeItem(slot, this.getMaxStackSize());
    }
}

