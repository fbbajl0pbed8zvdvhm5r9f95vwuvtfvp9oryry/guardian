package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class MinecartItem__78919150 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY() + var3.getOffsetY() * 1.125F;
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        int var11 = var1.getBlockX() + var3.getOffsetX();
        int var12 = var1.getBlockY() + var3.getOffsetY();
        int var13 = var1.getBlockZ() + var3.getOffsetZ();
        Block var14 = var4.getBlock(var11, var12, var13);
        double var15;
        if (AbstractRailBlock.isRail(var14)) {
            var15 = 0.0;
        } else {
            if (var14.getMaterial() != Material.AIR || !AbstractRailBlock.isRail(var4.getBlock(var11, var12 - 1, var13))) {
                return this.fallback.dispense(var1, var2);
            }

            var15 = -1.0;
        }

        MinecartEntity var17 = MinecartEntity.create(var4, var5, var7 + var15, var9, ((MinecartItem)var2.getItem()).type);
        if (var2.hasCustomHoverName()) {
            var17.setCustomName(var2.getHoverName());
        }

        var4.addEntity(var17);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

