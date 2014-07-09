package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.AbstractRailBlock__Shape;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.RailBlock;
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
        AbstractRailBlock__Shape var13 = var12.getBlock() instanceof AbstractRailBlock
            ? (AbstractRailBlock__Shape)var12.get(((AbstractRailBlock)var12.getBlock()).getShapeProperty())
            : AbstractRailBlock__Shape.NORTH_SOUTH;
        double var14;
        if (AbstractRailBlock.isRail(var12)) {
            if (var13.isAscending()) {
                var14 = 0.6;
            } else {
                var14 = 0.1;
            }
        } else {
            if (var12.getBlock().getMaterial() != Material.AIR || !AbstractRailBlock.isRail(var4.getBlockState(var11.down()))) {
                return this.fallback.dispense(var1, var2);
            }

            BlockState var16 = var4.getBlockState(var11.down());
            AbstractRailBlock__Shape var17 = var16.getBlock() instanceof AbstractRailBlock
                ? (AbstractRailBlock__Shape)var16.get(((RailBlock)var16.getBlock()).getShapeProperty())
                : AbstractRailBlock__Shape.NORTH_SOUTH;
            if (var3 != Direction.DOWN && var17.isAscending()) {
                var14 = -0.4;
            } else {
                var14 = -0.9;
            }
        }

        MinecartEntity var18 = MinecartEntity.create(var4, var5, var7 + var14, var9, MinecartItem.m_29741917((MinecartItem)var2.getItem()));
        if (var2.hasCustomHoverName()) {
            var18.setCustomName(var2.getHoverName());
        }

        var4.addEntity(var18);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1000, var1.getPos(), 0);
    }
}

