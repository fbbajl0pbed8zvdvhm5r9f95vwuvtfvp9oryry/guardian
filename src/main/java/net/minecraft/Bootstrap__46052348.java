package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__46052348 extends DispenseItemBehavior {
    private boolean ignited = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        if (var4.isAir(var5, var6, var7)) {
            var4.setBlock(var5, var6, var7, Block.FIRE.id);
            if (var2.takeDamage(1, var4.random)) {
                var2.size = 0;
            }
        } else if (var4.getBlock(var5, var6, var7) == Block.TNT.id) {
            Block.TNT.onBroken(var4, var5, var6, var7, 1);
            var4.removeBlock(var5, var6, var7);
        } else {
            this.ignited = false;
        }

        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        if (this.ignited) {
            var1.getWorld().doEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        }
    }
}

