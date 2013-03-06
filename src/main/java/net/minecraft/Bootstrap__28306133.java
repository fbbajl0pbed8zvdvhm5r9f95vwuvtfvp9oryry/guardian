package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__28306133 extends DispenseItemBehavior {
    private boolean dyed = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        if (var2.getMetadata() == 15) {
            Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
            World var4 = var1.getWorld();
            int var5 = var1.getBlockX() + var3.getOffsetX();
            int var6 = var1.getBlockY() + var3.getOffsetY();
            int var7 = var1.getBlockZ() + var3.getOffsetZ();
            if (DyeItem.fertilize(var2, var4, var5, var6, var7)) {
                if (!var4.isMultiplayer) {
                    var4.doEvent(2005, var5, var6, var7, 0);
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
            var1.getWorld().doEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        }
    }
}

