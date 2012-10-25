package net.minecraft.screen;

import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public class Generic3x3ScreenHandler extends ScreenHandler {
    private DispenserBlockEntity field_4155;

    public Generic3x3ScreenHandler(Inventory var1, DispenserBlockEntity var2) {
        this.field_4155 = var2;

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 3; var4++) {
                this.addSlot(new Slot(var2, var4 + var3 * 3, 62 + var4 * 18, 17 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var7 = 0; var7 < 9; var7++) {
                this.addSlot(new Slot(var1, var7 + var5 * 9 + 9, 8 + var7 * 18, 84 + var5 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.addSlot(new Slot(var1, var6, 8 + var6 * 18, 142));
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.field_4155.canPlayerUseInv(var1);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 < 9) {
                if (!this.insertItem(var5, 9, 45, true)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 0, 9, false)) {
                return null;
            }

            if (var5.count == 0) {
                var4.setStack(null);
            } else {
                var4.markDirty();
            }

            if (var5.count == var3.count) {
                return null;
            }

            var4.onTakeItem(var1, var5);
        }

        return var3;
    }
}

