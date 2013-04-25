package net.minecraft.inventory.menu;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

class AnvilMenu__79481498 extends InventorySlot {
    AnvilMenu__79481498(AnvilMenu var1, Inventory var2, int var3, int var4, int var5, World var6, int var7, int var8, int var9) {
        super(var2, var3, var4, var5);
        this.f_55445974 = var1;
        this.f_05359163 = var6;
        this.f_88983887 = var7;
        this.f_90750314 = var8;
        this.f_22608232 = var9;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return false;
    }

    @Override
    public boolean canPickUp(PlayerEntity var1) {
        return (var1.abilities.creativeMode || var1.xpLevel >= this.f_55445974.repairCost) && this.f_55445974.repairCost > 0 && this.hasItem();
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        if (!var1.abilities.creativeMode) {
            var1.addXp(-this.f_55445974.repairCost);
        }

        AnvilMenu.m_14018683(this.f_55445974).setItem(0, null);
        if (AnvilMenu.m_61547772(this.f_55445974) > 0) {
            ItemStack var3 = AnvilMenu.m_14018683(this.f_55445974).getItem(1);
            if (var3 != null && var3.size > AnvilMenu.m_61547772(this.f_55445974)) {
                var3.size = var3.size - AnvilMenu.m_61547772(this.f_55445974);
                AnvilMenu.m_14018683(this.f_55445974).setItem(1, var3);
            } else {
                AnvilMenu.m_14018683(this.f_55445974).setItem(1, null);
            }
        } else {
            AnvilMenu.m_14018683(this.f_55445974).setItem(1, null);
        }

        this.f_55445974.repairCost = 0;
        if (!var1.abilities.creativeMode
            && !this.f_05359163.isMultiplayer
            && this.f_05359163.getBlock(this.f_88983887, this.f_90750314, this.f_22608232) == Block.ANVIL.id
            && var1.getRandom().nextFloat() < 0.12F) {
            int var6 = this.f_05359163.getBlockMetadata(this.f_88983887, this.f_90750314, this.f_22608232);
            int var4 = var6 & 3;
            int var5 = var6 >> 2;
            if (++var5 > 2) {
                this.f_05359163.removeBlock(this.f_88983887, this.f_90750314, this.f_22608232);
                this.f_05359163.doEvent(1020, this.f_88983887, this.f_90750314, this.f_22608232, 0);
            } else {
                this.f_05359163.setBlockMetadata(this.f_88983887, this.f_90750314, this.f_22608232, var4 | var5 << 2, 2);
                this.f_05359163.doEvent(1021, this.f_88983887, this.f_90750314, this.f_22608232, 0);
            }
        } else if (!this.f_05359163.isMultiplayer) {
            this.f_05359163.doEvent(1021, this.f_88983887, this.f_90750314, this.f_22608232, 0);
        }
    }
}

