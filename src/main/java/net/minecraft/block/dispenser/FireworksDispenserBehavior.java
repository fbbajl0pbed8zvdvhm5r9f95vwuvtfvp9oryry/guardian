package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;

final class FireworksDispenserBehavior extends ItemDispenserBehavior {
    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        double var4 = var1.getX() + var3.getOffsetX();
        double var6 = var1.getBlockY() + 0.2F;
        double var8 = var1.getZ() + var3.getOffsetZ();
        FireworkRocketEntity var10 = new FireworkRocketEntity(var1.getWorld(), var4, var6, var8, var2);
        var1.getWorld().spawnEntity(var10);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1002, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

