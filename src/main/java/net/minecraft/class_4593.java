package net.minecraft;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.enums.RailShape;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MinecartItem;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class class_4593 extends ItemDispenserBehavior {
    private final ItemDispenserBehavior field_5296 = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125;
        double var7 = Math.floor(var1.getY()) + var3.getOffsetY();
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125;
        BlockPos var11 = var1.getBlockPos().offset(var3);
        BlockState var12 = var4.getBlockState(var11);
        RailShape var13 = var12.getBlock() instanceof AbstractRailBlock
            ? (RailShape)var12.get(((AbstractRailBlock)var12.getBlock()).getShapeProperty())
            : RailShape.NORTH_SOUTH;
        double var14;
        if (AbstractRailBlock.isRail(var12)) {
            if (var13.isAscending()) {
                var14 = 0.6;
            } else {
                var14 = 0.1;
            }
        } else {
            if (var12.getBlock().getMaterial() != Material.AIR || !AbstractRailBlock.isRail(var4.getBlockState(var11.down()))) {
                return this.field_5296.dispense(var1, var2);
            }

            BlockState var16 = var4.getBlockState(var11.down());
            RailShape var17 = var16.getBlock() instanceof AbstractRailBlock
                ? (RailShape)var16.get(((AbstractRailBlock)var16.getBlock()).getShapeProperty())
                : RailShape.NORTH_SOUTH;
            if (var3 != Direction.DOWN && var17.isAscending()) {
                var14 = -0.4;
            } else {
                var14 = -0.9;
            }
        }

        AbstractMinecartEntity var18 = AbstractMinecartEntity.method_11164(
            var4, var5, var7 + var14, var9, MinecartItem.method_8436((MinecartItem)var2.getItem())
        );
        if (var2.hasCustomName()) {
            var18.setCustomName(var2.getCustomName());
        }

        var4.spawnEntity(var18);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
    }
}

