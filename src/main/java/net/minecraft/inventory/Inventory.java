package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Nameable;

public interface Inventory extends Nameable {
    int getSize();

    @Nullable
    ItemStack getItem(int i);

    @Nullable
    ItemStack removeItem(int i, int j);

    @Nullable
    ItemStack removeItemQuietly(int i);

    void setItem(int i, @Nullable ItemStack itemStack);

    int getMaxStackSize();

    void markDirty();

    boolean isValid(PlayerEntity playerEntity);

    void onOpen(PlayerEntity playerEntity);

    void onClose(PlayerEntity playerEntity);

    boolean isItemAllowed(int i, ItemStack itemStack);

    int getData(int i);

    void setData(int i, int j);

    int getDataSize();

    void clear();
}

