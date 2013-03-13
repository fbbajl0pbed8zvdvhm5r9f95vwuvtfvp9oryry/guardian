package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class DyeDispenserBehavior extends ItemDispenserBehavior {
    private boolean field_6076 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        if (var2.getData() == 15) {
            Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
            World var4 = var1.getWorld();
            int var5 = var1.getBlockX() + var3.getOffsetX();
            int var6 = var1.getBlockY() + var3.getOffsetY();
            int var7 = var1.getBlockZ() + var3.getOffsetZ();
            if (DyeItem.method_5460(var2, var4, var5, var6, var7)) {
                if (!var4.isClient) {
                    var4.dispatchEvent(2005, var5, var6, var7, 0);
                }
            } else {
                this.field_6076 = false;
            }

            return var2;
        } else {
            return super.dispenseSilently(var1, var2);
        }
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_6076) {
            var1.getWorld().dispatchEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        } else {
            var1.getWorld().dispatchEvent(1001, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        }
    }
}

