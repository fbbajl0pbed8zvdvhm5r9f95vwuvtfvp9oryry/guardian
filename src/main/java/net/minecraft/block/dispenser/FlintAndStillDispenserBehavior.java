package net.minecraft.block.dispenser;

import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class FlintAndStillDispenserBehavior extends ItemDispenserBehavior {
    private boolean field_6075 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        if (var4.isAir(var5, var6, var7)) {
            var4.method_4719(var5, var6, var7, Block.FIRE.id);
            if (var2.damage(1, var4.random)) {
                var2.count = 0;
            }
        } else if (var4.getBlock(var5, var6, var7) == Block.TNT.id) {
            Block.TNT.onDestroyed(var4, var5, var6, var7, 1);
            var4.method_4722(var5, var6, var7);
        } else {
            this.field_6075 = false;
        }

        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_6075) {
            var1.getWorld().dispatchEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        } else {
            var1.getWorld().dispatchEvent(1001, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
        }
    }
}

