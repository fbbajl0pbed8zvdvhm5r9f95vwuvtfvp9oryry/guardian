package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.slot.FurnaceResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class FurnaceMenu extends InventoryMenu {
    private FurnaceBlockEntity furnace;
    private int cookTime = 0;
    private int fuelTime = 0;
    private int totalFuelTime = 0;

    public FurnaceMenu(PlayerInventory var1, FurnaceBlockEntity var2) {
        this.furnace = var2;
        this.addSlot(new InventorySlot(var2, 0, 56, 17));
        this.addSlot(new InventorySlot(var2, 1, 56, 53));
        this.addSlot(new FurnaceResultSlot(var1.player, var2, 2, 116, 35));

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.addSlot(new InventorySlot(var1, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.addSlot(new InventorySlot(var1, var5, 8 + var5 * 18, 142));
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.furnace.cookTime);
        var1.onDataChanged(this, 1, this.furnace.fuelTime);
        var1.onDataChanged(this, 2, this.furnace.totalFuelTime);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (InventoryMenuListener var2 : this.listeners) {
            if (this.cookTime != this.furnace.cookTime) {
                var2.onDataChanged(this, 0, this.furnace.cookTime);
            }

            if (this.fuelTime != this.furnace.fuelTime) {
                var2.onDataChanged(this, 1, this.furnace.fuelTime);
            }

            if (this.totalFuelTime != this.furnace.totalFuelTime) {
                var2.onDataChanged(this, 2, this.furnace.totalFuelTime);
            }
        }

        this.cookTime = this.furnace.cookTime;
        this.fuelTime = this.furnace.fuelTime;
        this.totalFuelTime = this.furnace.totalFuelTime;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 == 0) {
            this.furnace.cookTime = var2;
        }

        if (var1 == 1) {
            this.furnace.fuelTime = var2;
        }

        if (var1 == 2) {
            this.furnace.totalFuelTime = var2;
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.furnace.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 == 2) {
                if (!this.moveItem(var4, 3, 39, true)) {
                    return null;
                }

                var3.onQuickMoved(var4, var2);
            } else if (var1 != 1 && var1 != 0) {
                if (SmeltingManager.getInstance().getResult(var4.getItem().id) != null) {
                    if (!this.moveItem(var4, 0, 1, false)) {
                        return null;
                    }
                } else if (FurnaceBlockEntity.isFuel(var4)) {
                    if (!this.moveItem(var4, 1, 2, false)) {
                        return null;
                    }
                } else if (var1 >= 3 && var1 < 30) {
                    if (!this.moveItem(var4, 30, 39, false)) {
                        return null;
                    }
                } else if (var1 >= 30 && var1 < 39 && !this.moveItem(var4, 3, 30, false)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 3, 39, false)) {
                return null;
            }

            if (var4.size == 0) {
                var3.setItem(null);
            } else {
                var3.markDirty();
            }

            if (var4.size == var2.size) {
                return null;
            }

            var3.onItemRemoved(var4);
        }

        return var2;
    }
}

