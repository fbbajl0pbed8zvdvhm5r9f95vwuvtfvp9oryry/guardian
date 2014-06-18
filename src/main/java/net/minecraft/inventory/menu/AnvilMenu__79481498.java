package net.minecraft.inventory.menu;

import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class AnvilMenu__79481498 extends InventorySlot {
    AnvilMenu__79481498(AnvilMenu var1, Inventory var2, int var3, int var4, int var5, World var6, BlockPos var7) {
        super(var2, var3, var4, var5);
        this.f_55445974 = var1;
        this.f_05359163 = var6;
        this.f_75875169 = var7;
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
        BlockState var5 = this.f_05359163.getBlockState(this.f_75875169);
        if (!var1.abilities.creativeMode && !this.f_05359163.isClient && var5.getBlock() == Blocks.ANVIL && var1.getRandom().nextFloat() < 0.12F) {
            int var4 = (Integer)var5.get(AnvilBlock.DAMAGE);
            if (++var4 > 2) {
                this.f_05359163.removeBlock(this.f_75875169);
                this.f_05359163.doEvent(1020, this.f_75875169, 0);
            } else {
                this.f_05359163.setBlockState(this.f_75875169, var5.set(AnvilBlock.DAMAGE, var4), 2);
                this.f_05359163.doEvent(1021, this.f_75875169, 0);
            }
        } else if (!this.f_05359163.isClient) {
            this.f_05359163.doEvent(1021, this.f_75875169, 0);
        }
    }
}

