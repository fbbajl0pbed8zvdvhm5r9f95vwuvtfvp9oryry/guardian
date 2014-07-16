package net.minecraft.block;

import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockSource;
import net.minecraft.world.World;

public class DropperBlock extends DispenserBlock {
    private final DispenseBehavior dispenseBehavior = new DispenseItemBehavior();

    @Override
    protected DispenseBehavior getDispenseBehavior(ItemStack var1) {
        return this.dispenseBehavior;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DropperBlockEntity();
    }

    @Override
    protected void dispense(World var1, BlockPos var2) {
        BlockSource var3 = new BlockSource(var1, var2);
        DispenserBlockEntity var4 = (DispenserBlockEntity)var3.getBlockEntity();
        if (var4 != null) {
            int var5 = var4.pickNonEmptySlot();
            if (var5 < 0) {
                var1.doEvent(1001, var2, 0);
            } else {
                ItemStack var6 = var4.getItem(var5);
                if (var6 != null) {
                    Direction var7 = (Direction)var1.getBlockState(var2).get(FACING);
                    BlockPos var8 = var2.offset(var7);
                    Inventory var9 = HopperBlockEntity.getInventoryAt(var1, var8.getX(), var8.getY(), var8.getZ());
                    ItemStack var10;
                    if (var9 == null) {
                        var10 = this.dispenseBehavior.dispense(var3, var6);
                        if (var10 != null && var10.size == 0) {
                            var10 = null;
                        }
                    } else {
                        var10 = HopperBlockEntity.pushItem(var9, var6.copy().split(1), var7.getOpposite());
                        if (var10 == null) {
                            var10 = var6.copy();
                            if (--var10.size == 0) {
                                var10 = null;
                            }
                        } else {
                            var10 = var6.copy();
                        }
                    }

                    var4.setItem(var5, var10);
                }
            }
        }
    }
}

