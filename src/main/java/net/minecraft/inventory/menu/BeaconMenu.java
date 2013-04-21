package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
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

