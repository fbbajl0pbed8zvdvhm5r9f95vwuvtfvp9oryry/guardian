package net.minecraft.inventory;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.Clearable;
import net.minecraft.world.Nameable;

public interface Inventory extends Clearable, Nameable {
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

    default int getData(int i) {
        return 0;
    }

    default void setData(int i, int j) {
    }

    default int getDataSize() {
        return 0;
    }

    default int getHeight() {
        return 0;
    }

    default int getWidth() {
        return 0;
    }
}

