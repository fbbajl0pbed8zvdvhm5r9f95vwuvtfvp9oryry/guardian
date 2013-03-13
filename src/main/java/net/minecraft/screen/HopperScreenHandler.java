package net.minecraft.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public class HopperScreenHandler extends ScreenHandler {
    private final Inventory inventory;

    public HopperScreenHandler(PlayerInventory var1, Inventory var2) {
        this.inventory = var2;
        var2.method_2390();
        byte var3 = 51;

        for (int var4 = 0; var4 < var2.getInvSize(); var4++) {
            this.addSlot(new Slot(var2, var4, 44 + var4 * 18, 20));
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.addSlot(new Slot(var1, var5 + var6 * 9 + 9, 8 + var5 * 18, var6 * 18 + var3));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new Slot(var1, var7, 8 + var7 * 18, 58 + var3));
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
        this.inventory.method_2387();
    }
}

