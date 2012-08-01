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

        for (ScreenHandlerListener var2 : this.listeners) {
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
    public ItemStack method_3265(int var1) {
        ItemStack var2 = null;
        Slot var3 = (Slot)this.slots.get(var1);
        if (var3 != null && var3.hasStack()) {
            ItemStack var4 = var3.getStack();
            var2 = var4.copy();
            if (var1 == 2) {
                if (!this.insertItem(var4, 3, 39, true)) {
                    return null;
                }

                var3.onStackChanged(var4, var2);
            } else if (var1 != 1 && var1 != 0) {
                if (SmeltingRecipeRegistry.getInstance().method_3490(var4.getItem().id) != null) {
                    if (!this.insertItem(var4, 0, 1, false)) {
                        return null;
                    }
                } else if (FurnaceBlockEntity.isFuel(var4)) {
                    if (!this.insertItem(var4, 1, 2, false)) {
                        return null;
                    }
                } else if (var1 >= 3 && var1 < 30) {
                    if (!this.insertItem(var4, 30, 39, false)) {
                        return null;
                    }
                } else if (var1 >= 30 && var1 < 39 && !this.insertItem(var4, 3, 30, false)) {
                    return null;
                }
            } else if (!this.insertItem(var4, 3, 39, false)) {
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

