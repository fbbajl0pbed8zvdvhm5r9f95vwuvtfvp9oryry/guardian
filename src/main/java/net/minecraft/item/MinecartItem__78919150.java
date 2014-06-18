package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.BlockPos;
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
        double var7 = Math.floor(var1.getY()) + var3.getOffsetY();
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        BlockPos var11 = var1.getPos().offset(var3);
        BlockState var12 = var4.getBlockState(var11);
        int var13 = var4.getBlockMetadata(var11) & 7;
        double var14;
        if (AbstractRailBlock.isRail(var12)) {
            if (var13 >= 2 && var13 <= 5) {
                var14 = 0.6;
            } else {
                var14 = 0.1;
            }
        } else {
            if (var12.getBlock().getMaterial() != Material.AIR || !AbstractRailBlock.isRail(var4.getBlockState(var11.down()))) {
                return this.fallback.dispense(var1, var2);
            }

            int var16 = var4.getBlockMetadata(var11.down()) & 7;
            if (var3 != Direction.DOWN && var16 >= 2 && var16 <= 5) {
                var14 = -0.4;
            } else {
                var14 = -0.9;
            }
        }

        MinecartEntity var17 = MinecartEntity.create(var4, var5, var7 + var14, var9, MinecartItem.m_29741917((MinecartItem)var2.getItem()));
        if (var2.hasCustomHoverName()) {
            var17.setCustomName(var2.getHoverName());
        }

        var4.addEntity(var17);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1000, var1.getPos(), 0);
    }
}

