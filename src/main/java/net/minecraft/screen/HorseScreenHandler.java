package net.minecraft.screen;

import net.minecraft.class_4555;
import net.minecraft.class_4556;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;

public class HorseScreenHandler extends ScreenHandler {
    private Inventory playerInv;
    private HorseBaseEntity entity;

    public HorseScreenHandler(Inventory var1, Inventory var2, HorseBaseEntity var3, PlayerEntity var4) {
        this.playerInv = var2;
        this.entity = var3;
        byte var5 = 3;
        var2.onInvOpen(var4);
        int var6 = (var5 - 4) * 18;
        this.addSlot(new class_4555(this, var2, 0, 8, 18));
        this.addSlot(new class_4556(this, var2, 1, 8, 36, var3));
        if (var3.hasChest()) {
            for (int var7 = 0; var7 < var5; var7++) {
                for (int var8 = 0; var8 < 5; var8++) {
                    this.addSlot(new Slot(var2, 2 + var8 + var7 * 5, 80 + var8 * 18, 18 + var7 * 18));
                }
            }
        }

        for (int var9 = 0; var9 < 3; var9++) {
            for (int var11 = 0; var11 < 9; var11++) {
                this.addSlot(new Slot(var1, var11 + var9 * 9 + 9, 8 + var11 * 18, 102 + var9 * 18 + var6));
            }
        }

        for (int var10 = 0; var10 < 9; var10++) {
            this.addSlot(new Slot(var1, var10, 8 + var10 * 18, 160 + var6));
        }
    }

    @Override
    public boolean canUse(PlayerEntity var1) {
        return this.playerInv.canPlayerUseInv(var1) && this.entity.isAlive() && this.entity.distanceTo(var1) < 8.0F;
    }

    @Override
    public ItemStack transferSlot(PlayerEntity var1, int var2) {
        ItemStack var3 = null;
        Slot var4 = (Slot)this.slots.get(var2);
        if (var4 != null && var4.hasStack()) {
            ItemStack var5 = var4.getStack();
            var3 = var5.copy();
            if (var2 < this.playerInv.getInvSize()) {
                if (!this.insertItem(var5, this.playerInv.getInvSize(), this.slots.size(), true)) {
                    return null;
                }
            } else if (this.getSlot(1).canInsert(var5) && !this.getSlot(1).hasStack()) {
                if (!this.insertItem(var5, 1, 2, false)) {
                    return null;
                }
            } else if (this.getSlot(0).canInsert(var5)) {
                if (!this.insertItem(var5, 0, 1, false)) {
                    return null;
                }
            } else if (this.playerInv.getInvSize() <= 2 || !this.insertItem(var5, 2, this.playerInv.getInvSize(), false)) {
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
        this.playerInv.onInvClose(var1);
    }
}

