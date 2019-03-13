package net.minecraft.inventory;

import java.util.Set;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.Clearable;

public interface Inventory extends Clearable {
    int getSize();

    boolean isEmpty();

    ItemStack getItem(int i);

    ItemStack removeItem(int i, int j);

    ItemStack removeItemQuietly(int i);

    void setItem(int i, ItemStack itemStack);

    default int getMaxStackSize() {
        return 64;
    }

    void markDirty();

    boolean isValid(PlayerEntity playerEntity);

    default void onOpen(PlayerEntity playerEntity) {
    }

    default void onClose(PlayerEntity playerEntity) {
    }

    default boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    default int m_71554186(Item item) {
        int i = 0;

        for (int j = 0; j < this.getSize(); j++) {
            ItemStack itemStack = this.getItem(j);
            if (itemStack.getItem().equals(item)) {
                i += itemStack.getSize();
            }
        }

        return i;
    }

    default boolean m_87163524(Set<Item> set) {
        for (int i = 0; i < this.getSize(); i++) {
            ItemStack itemStack = this.getItem(i);
            if (set.contains(itemStack.getItem()) && itemStack.getSize() > 0) {
                return true;
            }
        }

        return false;
    }
}

