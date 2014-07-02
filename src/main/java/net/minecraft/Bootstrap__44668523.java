package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__44668523 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY() + var3.getOffsetY() * 1.125F;
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        BlockPos var11 = var1.getPos().offset(var3);
        Material var12 = var4.getBlockState(var11).getBlock().getMaterial();
        double var13;
        if (Material.WATER.equals(var12)) {
            var13 = 1.0;
        } else {
            if (!Material.AIR.equals(var12) || !Material.WATER.equals(var4.getBlockState(var11.down()).getBlock().getMaterial())) {
                return this.fallback.dispense(var1, var2);
            }

            var13 = 0.0;
        }

        BoatEntity var15 = new BoatEntity(var4, var5, var7 + var13, var9);
        var4.addEntity(var15);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1000, var1.getPos(), 0);
    }
}

