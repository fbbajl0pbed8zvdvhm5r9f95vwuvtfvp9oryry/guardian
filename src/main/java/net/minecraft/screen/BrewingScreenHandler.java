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

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            ScreenHandlerListener var2 = (ScreenHandlerListener)this.listeners.get(var1);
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
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if ((var2 < 0 || var2 > 2) && var2 != 3) {
                if (!this.ingredientSlot.hasStack() && this.ingredientSlot.canInsert(var5)) {
                    if (!this.insertItem(var5, 3, 4, false)) {
                        return null;
                    }
                } else if (class_1005.method_3270(var3)) {
                    if (!this.insertItem(var5, 0, 3, false)) {
                        return null;
                    }
                } else if (var2 >= 4 && var2 < 31) {
                    if (!this.insertItem(var5, 31, 40, false)) {
                        return null;
                    }
                } else if (var2 >= 31 && var2 < 40) {
                    if (!this.insertItem(var5, 4, 31, false)) {
                        return null;
                    }
                } else if (!this.insertItem(var5, 4, 40, false)) {
                    return null;
                }
            } else {
                if (!this.insertItem(var5, 4, 40, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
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

