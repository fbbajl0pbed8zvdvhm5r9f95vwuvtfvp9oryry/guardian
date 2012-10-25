package net.minecraft.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.inventory.slot.class_1420;
import net.minecraft.item.ItemStack;

public class BeaconScreenHandler extends ScreenHandler {
    private BeaconBlockEntity field_5406;
    private final class_1420 field_5407;
    private int field_5408;
    private int field_5409;
    private int field_5410;

    public BeaconScreenHandler(PlayerInventory var1, BeaconBlockEntity var2) {
        this.field_5406 = var2;
        this.addSlot(this.field_5407 = new class_1420(this, var2, 0, 136, 110));
        byte var3 = 36;
        short var4 = 137;

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var6 = 0; var6 < 9; var6++) {
                this.addSlot(new Slot(var1, var6 + var5 * 9 + 9, var3 + var6 * 18, var4 + var5 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.addSlot(new Slot(var1, var7, var3 + var7 * 18, 58 + var4));
        }

        this.field_5408 = var2.getLevels();
        this.field_5409 = var2.getPrimary();
        this.field_5410 = var2.getSecondary();
    }

    @Override
    public void addListener(ScreenHandlerListener var1) {
        super.addListener(var1);
        var1.onScreenHandlerPropertyUpdate(this, 0, this.field_5408);
        var1.onScreenHandlerPropertyUpdate(this, 1, this.field_5409);
        var1.onScreenHandlerPropertyUpdate(this, 2, this.field_5410);
    }

    @Override
    public void sendContentUpdates() {
        super.sendContentUpdates();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setProperty(int var1, int var2) {
        if (var1 == 0) {
            this.field_5406.setLevels(var2);
        }

        if (var1 == 1) {
            this.field_5406.setPrimary(var2);
        }

        if (var1 == 2) {
            this.field_5406.setSecondary(var2);
        }
    }

    public BeaconBlockEntity method_4590() {
        return this.field_5406;
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.field_5406.canPlayerUseInv(var1);
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 == 0) {
                if (!this.insertItem(var5, 1, 37, true)) {
                    return null;
                }

                var4.onStackChanged(var5, var3);
            } else if (!this.field_5407.hasStack() && this.field_5407.canInsert(var5) && var5.count == 1) {
                if (!this.insertItem(var5, 0, 1, false)) {
                    return null;
                }
            } else if (var2 >= 1 && var2 < 28) {
                if (!this.insertItem(var5, 28, 37, false)) {
                    return null;
                }
            } else if (var2 >= 28 && var2 < 37) {
                if (!this.insertItem(var5, 1, 28, false)) {
                    return null;
                }
            } else if (!this.insertItem(var5, 1, 37, false)) {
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

