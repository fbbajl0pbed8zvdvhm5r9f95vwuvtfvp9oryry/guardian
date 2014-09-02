package net.minecraft.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public class ChestScreenHandler extends ScreenHandler {
    private Inventory inventory;
    private int height;

    public ChestScreenHandler(Inventory var1, Inventory var2, PlayerEntity var3) {
        this.inventory = var2;
        this.height = var2.getInvSize() / 9;
        var2.onInvOpen(var3);
        int var4 = (this.height - 4) * 18;

        for (int var5 = 0; var5 < this.height; var5++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.addSlot(new Slot(var2, var6 + var5 * 9, 8 + var6 * 18, 18 + var5 * 18));
            }
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.addSlot(new Slot(var1, var9 + var7 * 9 + 9, 8 + var9 * 18, 103 + var7 * 18 + var4));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.addSlot(new Slot(var1, var8, 8 + var8 * 18, 161 + var4));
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
            if (var2 < this.height * 9) {
                if (!this.insertItem(var5, this.height * 9, this.slots.size(), true)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 0, this.height * 9, false)) {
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

    public Inventory getInventory() {
        return this.inventory;
    }
}

