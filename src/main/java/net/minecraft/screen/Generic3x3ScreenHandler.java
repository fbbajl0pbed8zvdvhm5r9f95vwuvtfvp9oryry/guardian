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
    public ItemStack method_3265(int var1) {
        ItemStack var2 = null;
        Slot var3 = (Slot)this.slots.get(var1);
        if (var3 != null && var3.hasStack()) {
            ItemStack var4 = var3.getStack();
            var2 = var4.copy();
            if (var1 < 9) {
                if (!this.insertItem(var4, 9, 45, true)) {
                    return null;
                }
            } else if (!this.insertItem(var4, 0, 9, false)) {
                return null;
            }

            if (var4.count == 0) {
                var3.setStack(null);
            } else {
                var3.markDirty();
            }

            if (var4.count == var2.count) {
                return null;
            }

            var3.method_3298(var4);
        }

        return var2;
    }
}

