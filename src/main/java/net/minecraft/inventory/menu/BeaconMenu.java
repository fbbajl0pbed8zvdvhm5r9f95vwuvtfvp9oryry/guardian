package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;

public class BeaconMenu extends InventoryMenu {
    private BeaconBlockEntity beacon;
    private final BeaconMenu__PaymentSlot paymentSlot;
    private int levels;
    private int primaryEfect;
    private int secondaryEffect;

    public BeaconMenu(PlayerInventory var1, BeaconBlockEntity var2) {
        this.beacon = var2;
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

        this.levels = var2.getLevels();
        this.primaryEfect = var2.getPrimaryEffect();
        this.secondaryEffect = var2.getSecondaryEffect();
    }

    @Override
    public void addListener(InventoryMenuListener var1) {
        super.addListener(var1);
        var1.onDataChanged(this, 0, this.levels);
        var1.onDataChanged(this, 1, this.primaryEfect);
        var1.onDataChanged(this, 2, this.secondaryEffect);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int var1, int var2) {
        if (var1 == 0) {
            this.beacon.setLevels(var2);
        }

        if (var1 == 1) {
            this.beacon.setPrimaryEffect(var2);
        }

        if (var1 == 2) {
            this.beacon.setSecondaryEffect(var2);
        }
    }

    public BeaconBlockEntity getBeacon() {
        return this.beacon;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.beacon.isValid(var1);
    }

    @Override
    public ItemStack quickMoveItem(int var1) {
        ItemStack var2 = null;
        InventorySlot var3 = (InventorySlot)this.slots.get(var1);
        if (var3 != null && var3.hasItem()) {
            ItemStack var4 = var3.getItem();
            var2 = var4.copy();
            if (var1 == 0) {
                if (!this.moveItem(var4, 1, 37, true)) {
                    return null;
                }

                var3.onQuickMoved(var4, var2);
            } else if (!this.paymentSlot.hasItem() && this.paymentSlot.isItemAllowed(var4) && var4.size == 1) {
                if (!this.moveItem(var4, 0, 1, false)) {
                    return null;
                }
            } else if (var1 >= 1 && var1 < 28) {
                if (!this.moveItem(var4, 28, 37, false)) {
                    return null;
                }
            } else if (var1 >= 28 && var1 < 37) {
                if (!this.moveItem(var4, 1, 28, false)) {
                    return null;
                }
            } else if (!this.moveItem(var4, 1, 37, false)) {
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

