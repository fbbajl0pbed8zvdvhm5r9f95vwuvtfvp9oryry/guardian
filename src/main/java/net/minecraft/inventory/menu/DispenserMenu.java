package net.minecraft.inventory.menu;

import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class DispenserMenu extends InventoryMenu {
    private DispenserBlockEntity dispenser;

    public DispenserMenu(Inventory var1, DispenserBlockEntity var2) {
        this.dispenser = var2;

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 3; var4++) {
                this.addSlot(new InventorySlot(var2, var4 + var3 * 3, 62 + var4 * 18, 17 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var7 = 0; var7 < 9; var7++) {
                this.addSlot(new InventorySlot(var1, var7 + var5 * 9 + 9, 8 + var7 * 18, 84 + var5 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new InventorySlot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.dispenser.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 < 9) {
                if (!this.moveItem(var4, 9, 45, true)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 0, 9, false)) {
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

