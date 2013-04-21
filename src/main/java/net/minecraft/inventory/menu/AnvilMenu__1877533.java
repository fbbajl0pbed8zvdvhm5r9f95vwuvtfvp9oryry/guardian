package net.minecraft.inventory.menu;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

class AnvilMenu__1877533 extends InventorySlot {
    AnvilMenu__1877533(AnvilMenu var1, Inventory var2, int var3, int var4, int var5, World var6, int var7, int var8, int var9) {
        super(var2, var3, var4, var5);
        this.f_6428412 = var1;
        this.f_0403116 = var6;
        this.f_1075101 = var7;
        this.f_2132896 = var8;
        this.f_8108910 = var9;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return false;
    }

    @Override
    public boolean canPickUp(PlayerEntity var1) {
        return (var1.abilities.creativeMode || var1.xpLevel >= this.f_6428412.repairCost) && this.f_6428412.repairCost > 0 && this.hasItem();
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        if (!var1.abilities.creativeMode) {
            var1.addXp(-this.f_6428412.repairCost);
        }

        AnvilMenu.m_9330164(this.f_6428412).setItem(0, null);
        if (AnvilMenu.m_3894875(this.f_6428412) > 0) {
            ItemStack var3 = AnvilMenu.m_9330164(this.f_6428412).getItem(1);
            if (var3 != null && var3.size > AnvilMenu.m_3894875(this.f_6428412)) {
                var3.size = var3.size - AnvilMenu.m_3894875(this.f_6428412);
                AnvilMenu.m_9330164(this.f_6428412).setItem(1, var3);
            } else {
                AnvilMenu.m_9330164(this.f_6428412).setItem(1, null);
            }
        } else {
            AnvilMenu.m_9330164(this.f_6428412).setItem(1, null);
        }

        this.f_6428412.repairCost = 0;
        if (!var1.abilities.creativeMode
            && !this.f_0403116.isMultiplayer
            && this.f_0403116.getBlock(this.f_1075101, this.f_2132896, this.f_8108910) == Block.ANVIL.id
            && var1.getRandom().nextFloat() < 0.12F) {
            int var6 = this.f_0403116.getBlockMetadata(this.f_1075101, this.f_2132896, this.f_8108910);
            int var4 = var6 & 3;
            int var5 = var6 >> 2;
            if (++var5 > 2) {
                this.f_0403116.removeBlock(this.f_1075101, this.f_2132896, this.f_8108910);
                this.f_0403116.doEvent(1020, this.f_1075101, this.f_2132896, this.f_8108910, 0);
            } else {
                this.f_0403116.setBlockMetadata(this.f_1075101, this.f_2132896, this.f_8108910, var4 | var5 << 2, 2);
                this.f_0403116.doEvent(1021, this.f_1075101, this.f_2132896, this.f_8108910, 0);
            }
        } else if (!this.f_0403116.isMultiplayer) {
            this.f_0403116.doEvent(1021, this.f_1075101, this.f_2132896, this.f_8108910, 0);
        }
    }
}

