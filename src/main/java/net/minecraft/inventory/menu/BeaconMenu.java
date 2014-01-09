package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class BeaconMenu extends InventoryMenu {
    private Inventory inventory;
    private final BeaconMenu__PaymentSlot paymentSlot;

    public BeaconMenu(Inventory var1, Inventory var2) {
        this.inventory = var2;
        this.addSlot(this.paymentSlot = new BeaconMenu__PaymentSlot(this, var2, 0, 136, 110));
        byte var3 = 36;
        short var4 = 137;

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.addSlot(new InventorySlot(var1, var6 + var5 * 9 + 9, var3 + var6 * 18, var4 + var5 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new InventorySlot(var1, var7, var3 + var7 * 18, 58 + var4));
        }
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.updateData(this, this.inventory);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        this.inventory.setData(var1, var2);
    }

    public Inventory getBeacon() {
        return this.inventory;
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
            if (var2 == 0) {
                if (!this.moveItem(var5, 1, 37, true)) {
                    return null;
                }

                var4.onQuickMoved(var5, var3);
            } else if (!this.paymentSlot.hasItem() && this.paymentSlot.isItemAllowed(var5) && var5.size == 1) {
                if (!this.moveItem(var5, 0, 1, false)) {
                    return null;
                }
            } else if (var2 >= 1 && var2 < 28) {
                if (!this.moveItem(var5, 28, 37, false)) {
                    return null;
                }
            } else if (var2 >= 28 && var2 < 37) {
                if (!this.moveItem(var5, 1, 28, false)) {
                    return null;
                }
            } else if (!this.moveItem(var5, 1, 37, false)) {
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

