package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class BoatDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY() + var3.getOffsetY() * 1.125F;
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        int var11 = var1.getBlockX() + var3.getOffsetX();
        int var12 = var1.getBlockY() + var3.getOffsetY();
        int var13 = var1.getBlockZ() + var3.getOffsetZ();
        Material var14 = var4.getBlock(var11, var12, var13).getMaterial();
        double var15;
        if (Material.WATER.equals(var14)) {
            var15 = 1.0;
        } else {
            if (!Material.AIR.equals(var14) || !Material.WATER.equals(var4.getBlock(var11, var12 - 1, var13).getMaterial())) {
                return this.itemDispenserBehavior.dispense(var1, var2);
            }

            var15 = 0.0;
        }

        BoatEntity var17 = new BoatEntity(var4, var5, var7 + var15, var9);
        var4.spawnEntity(var17);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

