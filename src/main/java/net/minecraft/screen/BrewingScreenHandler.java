package net.minecraft.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1004;
import net.minecraft.inventory.slot.class_1005;
import net.minecraft.item.ItemStack;

public class BrewingScreenHandler extends ScreenHandler {
    private BrewingStandBlockEntity field_4092;
    private final Slot ingredientSlot;
    private int field_4094 = 0;

    public BrewingScreenHandler(PlayerInventory var1, BrewingStandBlockEntity var2) {
        this.field_4092 = var2;
        this.addSlot(new class_1005(var1.player, var2, 0, 56, 46));
        this.addSlot(new class_1005(var1.player, var2, 1, 79, 53));
        this.addSlot(new class_1005(var1.player, var2, 2, 102, 46));
        this.ingredientSlot = this.addSlot(new class_1004(this, var2, 3, 79, 17));

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
                this.addSlot(new Slot(var1, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 9; var5++) {
            this.addSlot(new Slot(var1, var5, 8 + var5 * 18, 142));
        }
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
        var1.onScreenHandlerPropertyUpdate(this, 0, this.field_4092.getBrewTime());
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();

        for (ScreenHandlerListener var2 : this.listeners) {
            if (this.field_4094 != this.field_4092.getBrewTime()) {
                var2.onScreenHandlerPropertyUpdate(this, 0, this.field_4092.getBrewTime());
            }
        }

        this.field_4094 = this.field_4092.getBrewTime();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 == 0) {
            this.field_4092.method_506(var2);
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.field_4092.canPlayerUseInv(var1);
    }

    @Override
    public ItemStack method_3265(int var1) {
        ItemStack var2 = null;
        Slot var3 = (Slot)this.slots.get(var1);
        if (var3 != null && var3.hasStack()) {
            ItemStack var4 = var3.getStack();
            var2 = var4.copy();
            if ((var1 < 0 || var1 > 2) && var1 != 3) {
                if (!this.ingredientSlot.hasStack() && this.ingredientSlot.canInsert(var4)) {
                    if (!this.insertItem(var4, 3, 4, false)) {
                        return null;
                    }
                } else if (class_1005.method_3270(var2)) {
                    if (!this.insertItem(var4, 0, 3, false)) {
                        return null;
                    }
                } else if (var1 >= 4 && var1 < 31) {
                    if (!this.insertItem(var4, 31, 40, false)) {
                        return null;
                    }
                } else if (var1 >= 31 && var1 < 40) {
                    if (!this.insertItem(var4, 4, 31, false)) {
                        return null;
                    }
                } else if (!this.insertItem(var4, 4, 40, false)) {
                    return null;
                }
            } else {
                if (!this.insertItem(var4, 4, 40, true)) {
                    return null;
                }

                var3.onStackChanged(var4, var2);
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

