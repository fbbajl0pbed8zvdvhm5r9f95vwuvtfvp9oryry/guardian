package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class class_4908 extends ItemDispenserBehavior {
    private boolean field_11745 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        if (var3.isAir(var4)) {
            var3.setBlockState(var4, Blocks.FIRE.getDefaultState());
            if (var2.damage(1, var3.random)) {
                var2.count = 0;
            }
        } else if (var3.getBlockState(var4).getBlock() == Blocks.TNT) {
            Blocks.TNT.onBreakByPlayer(var3, var4, Blocks.TNT.getDefaultState().with(TntBlock.EXPLODE, true));
            var3.setAir(var4);
        } else {
            this.field_11745 = false;
        }

        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_11745) {
            var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
        } else {
            var1.getWorld().syncGlobalEvent(1001, var1.getBlockPos(), 0);
        }
    }
}

