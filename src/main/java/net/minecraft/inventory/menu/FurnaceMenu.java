package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.inventory.slot.FurnaceResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class FurnaceMenu extends InventoryMenu {
    private final Inventory inventory;
    private int cookTime;
    private int totalCookTime;
    private int fuelTime;
    private int totalFuelTime;

    public FurnaceMenu(PlayerInventory var1, Inventory var2) {
        this.inventory = var2;
        this.addSlot(new InventorySlot(var2, 0, 56, 17));
        this.addSlot(new FurnaceFuelSlot(var2, 1, 56, 53));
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
        var1.updateData(this, this.inventory);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            InventoryMenuListener var2 = (InventoryMenuListener)this.listeners.get(var1);
            if (this.cookTime != this.inventory.getData(2)) {
                var2.onDataChanged(this, 2, this.inventory.getData(2));
            }

            if (this.fuelTime != this.inventory.getData(0)) {
                var2.onDataChanged(this, 0, this.inventory.getData(0));
            }

            if (this.totalFuelTime != this.inventory.getData(1)) {
                var2.onDataChanged(this, 1, this.inventory.getData(1));
            }

            if (this.totalCookTime != this.inventory.getData(3)) {
                var2.onDataChanged(this, 3, this.inventory.getData(3));
            }
        }

        this.cookTime = this.inventory.getData(2);
        this.fuelTime = this.inventory.getData(0);
        this.totalFuelTime = this.inventory.getData(1);
        this.totalCookTime = this.inventory.getData(3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        this.inventory.setData(var1, var2);
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.inventory.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 == 2) {
                if (!this.moveItem(var5, 3, 39, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
            } else if (var2 != 1 && var2 != 0) {
                if (SmeltingManager.getInstance().getResult(var5) != null) {
                    if (!this.moveItem(var5, 0, 1, false)) {
                        return null;
                    }
                } else if (FurnaceBlockEntity.isFuel(var5)) {
                    if (!this.moveItem(var5, 1, 2, false)) {
                        return null;
                    }
                } else if (var2 >= 3 && var2 < 30) {
                    if (!this.moveItem(var5, 30, 39, false)) {
                        return null;
                    }
                } else if (var2 >= 30 && var2 < 39 && !this.moveItem(var5, 3, 30, false)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 3, 39, false)) {
                return null;
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }

            if (var5.size == var3.size) {
                return null;
            }

            var4.onItemRemoved(var1, var5);
        }

        return var3;
    }
}

