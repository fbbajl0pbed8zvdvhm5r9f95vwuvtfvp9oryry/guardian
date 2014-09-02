package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class class_4922 extends ItemDispenserBehavior {
    private final ItemDispenserBehavior field_11742 = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY() + var3.getOffsetY() * 1.125F;
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        BlockPos var11 = var1.getBlockPos().offset(var3);
        Material var12 = var4.getBlockState(var11).getBlock().getMaterial();
        double var13;
        if (Material.WATER.equals(var12)) {
            var13 = 1.0;
        } else {
            if (!Material.AIR.equals(var12) || !Material.WATER.equals(var4.getBlockState(var11.down()).getBlock().getMaterial())) {
                return this.field_11742.dispense(var1, var2);
            }

            var13 = 0.0;
        }

        BoatEntity var15 = new BoatEntity(var4, var5, var7 + var13, var9);
        var4.spawnEntity(var15);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
    }
}

