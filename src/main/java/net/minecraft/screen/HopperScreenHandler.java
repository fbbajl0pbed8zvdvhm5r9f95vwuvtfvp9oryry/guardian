package net.minecraft.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public class HopperScreenHandler extends ScreenHandler {
    private final Inventory inventory;

    public HopperScreenHandler(PlayerInventory var1, Inventory var2, PlayerEntity var3) {
        this.inventory = var2;
        var2.onInvOpen(var3);
        byte var4 = 51;

        for (int var5 = 0; var5 < var2.getInvSize(); var5++) {
            this.addSlot(new Slot(var2, var5, 44 + var5 * 18, 20));
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.addSlot(new Slot(var1, var6 + var7 * 9 + 9, 8 + var6 * 18, var7 * 18 + var4));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new Slot(var1, var8, 8 + var8 * 18, 58 + var4));
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.inventory.canPlayerUseInv(var1);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 < this.inventory.getInvSize()) {
                if (!this.insertItem(var5, this.inventory.getInvSize(), this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 0, this.inventory.getInvSize(), false)) {
                return null;
            }

            if (var5.count == 0) {
                var4.setStack(null);
            } else {
                var4.markDirty();
            }
        }

        return var3;
    }

    @Override
    public void close(PlayerEntity var1) {
        super.close(var1);
        this.inventory.onInvClose(var1);
    }
}

