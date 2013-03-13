package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.TntEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class TNTDispenserBehavior extends ItemDispenserBehavior {
    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        TntEntity var8 = new TntEntity(var4, var5 + 0.5F, var6 + 0.5F, var7 + 0.5F, null);
        var4.spawnEntity(var8);
        var2.count--;
        return var2;
    }
}

