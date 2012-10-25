package net.minecraft.inventory.slot;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.world.World;

class class_1423 extends Slot {
    class_1423(AnvilScreenHandler var1, Inventory var2, int var3, int var4, int var5, World var6, int var7, int var8, int var9) {
        super(var2, var3, var4, var5);
        this.field_5428 = var1;
        this.field_5424 = var6;
        this.field_5425 = var7;
        this.field_5426 = var8;
        this.field_5427 = var9;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return false;
    }

    @Override
    public boolean canTakeItems(PlayerEntity var1) {
        return (var1.abilities.creativeMode || var1.experienceLevel >= this.field_5428.repairCost) && this.field_5428.repairCost > 0 && this.hasStack();
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        if (!var1.abilities.creativeMode) {
            var1.incrementXp(-this.field_5428.repairCost);
        }

        AnvilScreenHandler.method_4594(this.field_5428).setInvStack(0, null);
        if (AnvilScreenHandler.method_4595(this.field_5428) > 0) {
            ItemStack var3 = AnvilScreenHandler.method_4594(this.field_5428).getInvStack(1);
            if (var3 != null && var3.count > AnvilScreenHandler.method_4595(this.field_5428)) {
                var3.count = var3.count - AnvilScreenHandler.method_4595(this.field_5428);
                AnvilScreenHandler.method_4594(this.field_5428).setInvStack(1, var3);
            } else {
                AnvilScreenHandler.method_4594(this.field_5428).setInvStack(1, null);
            }
        } else {
            AnvilScreenHandler.method_4594(this.field_5428).setInvStack(1, null);
        }

        this.field_5428.repairCost = 0;
        if (!var1.abilities.creativeMode
            && !this.field_5424.isClient
            && this.field_5424.getBlock(this.field_5425, this.field_5426, this.field_5427) == Block.ANVIL_BLOCK.id
            && var1.method_2618().nextFloat() < 0.12F) {
            int var6 = this.field_5424.getBlockData(this.field_5425, this.field_5426, this.field_5427);
            int var4 = var6 & 3;
            int var5 = var6 >> 2;
            if (++var5 > 2) {
                this.field_5424.method_3690(this.field_5425, this.field_5426, this.field_5427, 0);
                this.field_5424.dispatchEvent(1020, this.field_5425, this.field_5426, this.field_5427, 0);
            } else {
                this.field_5424.method_3672(this.field_5425, this.field_5426, this.field_5427, var4 | var5 << 2);
                this.field_5424.dispatchEvent(1021, this.field_5425, this.field_5426, this.field_5427, 0);
            }
        } else if (!this.field_5424.isClient) {
            this.field_5424.dispatchEvent(1021, this.field_5425, this.field_5426, this.field_5427, 0);
        }
    }
}

