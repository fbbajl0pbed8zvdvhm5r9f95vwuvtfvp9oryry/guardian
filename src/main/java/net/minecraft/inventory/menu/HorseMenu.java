package net.minecraft.inventory.menu;

import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class HorseMenu extends InventoryMenu {
    private Inventory inventory;
    private HorseBaseEntity horse;

    public HorseMenu(Inventory var1, Inventory var2, HorseBaseEntity var3, PlayerEntity var4) {
        this.inventory = var2;
        this.horse = var3;
        byte var5 = 3;
        var2.onOpen(var4);
        int var6 = (var5 - 4) * 18;
        this.addSlot(new HorseMenu__76514197(this, var2, 0, 8, 18));
        this.addSlot(new HorseMenu__16350459(this, var2, 1, 8, 36, var3));
        if (var3.hasChest()) {
            for (int var7 = 0; var7 < var5; var7++) {
                for (int var8 = 0; var8 < 5; var8++) {
                    this.addSlot(new InventorySlot(var2, 2 + var8 + var7 * 5, 80 + var8 * 18, 18 + var7 * 18));
                }
            }
        }

        for (int var9 = 0; var9 < 3; var9++) {
            for (int var11 = 0; var11 < 9; var11++) {
                this.addSlot(new InventorySlot(var1, var11 + var9 * 9 + 9, 8 + var11 * 18, 102 + var9 * 18 + var6));
            }
        }

        for (int var10 = 0; var10 < 9; var10++) {
            this.addSlot(new InventorySlot(var1, var10, 8 + var10 * 18, 160 + var6));
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.inventory.isValid(var1) && this.horse.isAlive() && this.horse.distanceTo(var1) < 8.0F;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        InventorySlot var4 = (InventorySlot)this.slots.get(var2);
        if (var4 != null && var4.hasItem()) {
            ItemStack var5 = var4.getItem();
            var3 = var5.copy();
            if (var2 < this.inventory.getSize()) {
                if (!this.moveItem(var5, this.inventory.getSize(), this.slots.size(), true)) {
                    return null;
                }
            } else if (this.getSlot(1).isItemAllowed(var5) && !this.getSlot(1).hasItem()) {
                if (!this.moveItem(var5, 1, 2, false)) {
                    return null;
                }
            } else if (this.getSlot(0).isItemAllowed(var5)) {
                if (!this.moveItem(var5, 0, 1, false)) {
                    return null;
                }
            } else if (this.inventory.getSize() <= 2 || !this.moveItem(var5, 2, this.inventory.getSize(), false)) {
                return null;
            }

            if (var5.size == 0) {
                var4.setItem(null);
            } else {
                var4.markDirty();
            }
        }

        return var3;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.inventory.onClose(var1);
    }
}

