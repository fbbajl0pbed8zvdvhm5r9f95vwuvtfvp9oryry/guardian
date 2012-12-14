package net.minecraft.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.FurnaceOutputSlot;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.SmeltingRecipeRegistry;

public class FurnaceScreenHandler extends ScreenHandler {
    private FurnaceBlockEntity field_4122;
    private int cookTime = 0;
    private int field_4124 = 0;
    private int field_4125 = 0;

    public FurnaceScreenHandler(PlayerInventory var1, FurnaceBlockEntity var2) {
        this.field_4122 = var2;
        this.addSlot(new Slot(var2, 0, 56, 17));
        this.addSlot(new Slot(var2, 1, 56, 53));
        this.addSlot(new FurnaceOutputSlot(var1.player, var2, 2, 116, 35));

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
        var1.onScreenHandlerPropertyUpdate(this, 0, this.field_4122.field_547);
        var1.onScreenHandlerPropertyUpdate(this, 1, this.field_4122.fuelTime);
        var1.onScreenHandlerPropertyUpdate(this, 2, this.field_4122.totalFuelTime);
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();

        for (int var1 = 0; var1 < this.listeners.size(); var1++) {
            ScreenHandlerListener var2 = (ScreenHandlerListener)this.listeners.get(var1);
            if (this.cookTime != this.field_4122.field_547) {
                var2.onScreenHandlerPropertyUpdate(this, 0, this.field_4122.field_547);
            }

            if (this.field_4124 != this.field_4122.fuelTime) {
                var2.onScreenHandlerPropertyUpdate(this, 1, this.field_4122.fuelTime);
            }

            if (this.field_4125 != this.field_4122.totalFuelTime) {
                var2.onScreenHandlerPropertyUpdate(this, 2, this.field_4122.totalFuelTime);
            }
        }

        this.cookTime = this.field_4122.field_547;
        this.field_4124 = this.field_4122.fuelTime;
        this.field_4125 = this.field_4122.totalFuelTime;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 == 0) {
            this.field_4122.field_547 = var2;
        }

        if (var1 == 1) {
            this.field_4122.fuelTime = var2;
        }

        if (var1 == 2) {
            this.field_4122.totalFuelTime = var2;
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.field_4122.canPlayerUseInv(var1);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 2) {
                if (!this.insertItem(var5, 3, 39, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (var2 != 1 && var2 != 0) {
                if (SmeltingRecipeRegistry.getInstance().method_3490(var5.getItem().id) != null) {
                    if (!this.insertItem(var5, 0, 1, false)) {
                        return null;
                    }
                } else if (FurnaceBlockEntity.isFuel(var5)) {
                    if (!this.insertItem(var5, 1, 2, false)) {
                        return null;
                    }
                } else if (var2 >= 3 && var2 < 30) {
                    if (!this.insertItem(var5, 30, 39, false)) {
                        return null;
                    }
                } else if (var2 >= 30 && var2 < 39 && !this.insertItem(var5, 3, 30, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 3, 39, false)) {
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

