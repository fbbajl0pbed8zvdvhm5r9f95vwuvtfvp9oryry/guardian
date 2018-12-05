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

    int getMaxStackSize();

    void markDirty();

    boolean isValid(PlayerEntity playerEntity);

    void onOpen(PlayerEntity playerEntity);

    void onClose(PlayerEntity playerEntity);

    boolean isItemAllowed(int i, ItemStack itemStack);

    int getData(int i);

    void setData(int i, int j);

    int getDataSize();

    default int getHeight() {
        return 0;
    }

    default int getWidth() {
        return 0;
    }
}

