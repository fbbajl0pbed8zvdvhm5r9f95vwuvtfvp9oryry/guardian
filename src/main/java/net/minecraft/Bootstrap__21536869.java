package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__21536869 extends DispenseItemBehavior {
    private boolean spawnedGolem = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        PumpkinBlock var5 = (PumpkinBlock)Blocks.PUMPKIN;
        if (var3.isAir(var4) && var5.canSpawnGolem(var3, var4)) {
            if (!var3.isClient) {
                var3.setBlockState(var4, var5.defaultState(), 3);
            }

            var2.size--;
        } else {
            this.spawnedGolem = false;
        }

        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        if (this.spawnedGolem) {
            var1.getWorld().doEvent(1000, var1.getPos(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getPos(), 0);
        }
    }
}

