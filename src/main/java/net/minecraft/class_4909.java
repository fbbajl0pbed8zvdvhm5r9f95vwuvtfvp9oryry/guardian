package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class class_4909 extends ItemDispenserBehavior {
    private boolean field_11746 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        if (DyeColor.WHITE == DyeColor.getById(var2.getData())) {
            World var3 = var1.getWorld();
            BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
            if (DyeItem.fertilize(var2, var3, var4)) {
                if (!var3.isClient) {
                    var3.syncGlobalEvent(2005, var4, 0);
                }
            } else {
                this.field_11746 = false;
            }

            return var2;
        } else {
            return super.dispenseSilently(var1, var2);
        }
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_11746) {
            var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
        } else {
            var1.getWorld().syncGlobalEvent(1001, var1.getBlockPos(), 0);
        }
    }
}

