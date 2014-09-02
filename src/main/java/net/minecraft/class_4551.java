package net.minecraft;

import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_4551 extends Slot {
    class_4551(AnvilScreenHandler var1, Inventory var2, int var3, int var4, int var5, World var6, BlockPos var7) {
        super(var2, var3, var4, var5);
        this.field_5428 = var1;
        this.field_5424 = var6;
        this.field_12139 = var7;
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
        BlockState var5 = this.field_5424.getBlockState(this.field_12139);
        if (!var1.abilities.creativeMode && !this.field_5424.isClient && var5.getBlock() == Blocks.ANVIL && var1.getRandom().nextFloat() < 0.12F) {
            int var4 = (Integer)var5.get(AnvilBlock.DAMAGE);
            if (++var4 > 2) {
                this.field_5424.setAir(this.field_12139);
                this.field_5424.syncGlobalEvent(1020, this.field_12139, 0);
            } else {
                this.field_5424.setBlockState(this.field_12139, var5.with(AnvilBlock.DAMAGE, var4), 2);
                this.field_5424.syncGlobalEvent(1021, this.field_12139, 0);
            }
        } else if (!this.field_5424.isClient) {
            this.field_5424.syncGlobalEvent(1021, this.field_12139, 0);
        }
    }
}

