package net.minecraft.inventory;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public interface Inventory {
    int getInvSize();

    ItemStack getInvStack(int slot);

    ItemStack takeInvStack(int slot, int amount);

    ItemStack removeInvStack(int slot);

    void setInvStack(int slot, ItemStack stack);

    String getInvName();

    boolean hasCustomName();

    int getInvMaxStackAmount();

    void markDirty();

    boolean canPlayerUseInv(PlayerEntity player);

    void method_2390();

    void method_2387();

    boolean isValidInvStack(int slot, ItemStack stack);
}

