package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public interface Inventory {
    int getSize();

    ItemStack getItem(int i);

    ItemStack removeItem(int i, int j);

    ItemStack removeItemQuietly(int i);

    void setItem(int i, ItemStack itemStack);

    String getInventoryName();

    boolean hasCustomName();

    int getMaxStackSize();

    void markDirty();

    boolean isValid(PlayerEntity playerEntity);

    void onOpen();

    void onClose();

    boolean isItemAllowed(int i, ItemStack itemStack);
}

