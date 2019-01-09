package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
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
}

