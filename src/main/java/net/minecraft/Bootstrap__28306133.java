package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__28306133 extends DispenseItemBehavior {
    private boolean dyed = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        if (DyeColor.WHITE == DyeColor.byMetadata(var2.getMetadata())) {
            World var3 = var1.getWorld();
            BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
            if (DyeItem.fertilize(var2, var3, var4)) {
                if (!var3.isClient) {
                    var3.doEvent(2005, var4, 0);
                }
            } else {
                this.dyed = false;
            }

            return var2;
        } else {
            return super.dispenseItem(var1, var2);
        }
    }

    @Override
    protected void playSound(IBlockSource var1) {
        if (this.dyed) {
            var1.getWorld().doEvent(1000, var1.getPos(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getPos(), 0);
        }
    }
}

