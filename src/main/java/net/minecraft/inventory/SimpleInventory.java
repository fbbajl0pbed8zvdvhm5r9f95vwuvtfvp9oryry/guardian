package net.minecraft.inventory;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class SimpleInventory implements Inventory {
    private String name;
    private int size;
    private ItemStack[] inventory;
    private List listeners;
    private boolean hasCustomName;

    public SimpleInventory(String var1, boolean var2, int var3) {
        this.name = var1;
        this.hasCustomName = var2;
        this.size = var3;
        this.inventory = new ItemStack[var3];
    }

    public void addListener(SimpleInventoryListener var1) {
        if (this.listeners == null) {
            this.listeners = new ArrayList();
        }

        this.listeners.add(var1);
    }

    public void removeListener(SimpleInventoryListener var1) {
        this.listeners.remove(var1);
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return var1 >= 0 && var1 < this.inventory.length ? this.inventory[var1] : null;
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].count <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].count == 0) {
                this.inventory[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }

        this.markDirty();
    }

    @Override
    public int getInvSize() {
        return this.size;
    }

    @Override
    public String getInvName() {
        return this.name;
    }

    @Override
    public boolean hasCustomName() {
        return this.hasCustomName;
    }

    public void setName(String var1) {
        this.hasCustomName = true;
        this.name = var1;
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void markDirty() {
        if (this.listeners != null) {
            for (int var1 = 0; var1 < this.listeners.size(); var1++) {
                ((SimpleInventoryListener)this.listeners.get(var1)).onChanged(this);
            }
        }
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return true;
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }
}

