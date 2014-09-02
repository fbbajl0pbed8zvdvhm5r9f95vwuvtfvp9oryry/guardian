package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class class_4912 extends ItemDispenserBehavior {
    private boolean field_11748 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        PumpkinBlock var5 = (PumpkinBlock)Blocks.PUMPKIN;
        if (var3.isAir(var4) && var5.canDispense(var3, var4)) {
            if (!var3.isClient) {
                var3.setBlockState(var4, var5.getDefaultState(), 3);
            }

            var2.count--;
        } else {
            this.field_11748 = false;
        }

        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_11748) {
            var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
        } else {
            var1.getWorld().syncGlobalEvent(1001, var1.getBlockPos(), 0);
        }
    }
}

