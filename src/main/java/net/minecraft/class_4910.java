package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class class_4910 extends ItemDispenserBehavior {
    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        TntEntity var5 = new TntEntity(var3, var4.getX() + 0.5, var4.getY(), var4.getZ() + 0.5, null);
        var3.spawnEntity(var5);
        var3.playSound(var5, "game.tnt.primed", 1.0F, 1.0F);
        var2.count--;
        return var2;
    }
}

