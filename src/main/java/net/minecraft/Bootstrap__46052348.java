package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__46052348 extends DispenseItemBehavior {
    private boolean ignited = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        if (var3.isAir(var4)) {
            var3.setBlockState(var4, Blocks.FIRE.defaultState());
            if (var2.takeDamage(1, var3.random)) {
                var2.size = 0;
            }
        } else if (var3.getBlockState(var4).getBlock() == Blocks.TNT) {
            Blocks.TNT.onBroken(var3, var4, Blocks.TNT.defaultState().set(TntBlock.EXPLODE, true));
            var3.removeBlock(var4);
        } else {
            this.ignited = false;
        }

        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        if (this.ignited) {
            var1.getWorld().doEvent(1000, var1.getPos(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getPos(), 0);
        }
    }
}

