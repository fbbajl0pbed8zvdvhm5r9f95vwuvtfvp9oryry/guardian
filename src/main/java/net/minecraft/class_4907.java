package net.minecraft;

import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class class_4907 extends ItemDispenserBehavior {
    private final ItemDispenserBehavior field_11744 = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        BlockState var5 = var3.getBlockState(var4);
        Block var6 = var5.getBlock();
        Material var7 = var6.getMaterial();
        Item var8;
        if (Material.WATER.equals(var7) && var6 instanceof AbstractFluidBlock && (Integer)var5.get(AbstractFluidBlock.LEVEL) == 0) {
            var8 = Items.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var7) || !(var6 instanceof AbstractFluidBlock) || (Integer)var5.get(AbstractFluidBlock.LEVEL) != 0) {
                return super.dispenseSilently(var1, var2);
            }

            var8 = Items.LAVA_BUCKET;
        }

        var3.setAir(var4);
        if (--var2.count == 0) {
            var2.setItem(var8);
            var2.count = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).addToFirstFreeSlot(new ItemStack(var8)) < 0) {
            this.field_11744.dispense(var1, new ItemStack(var8));
        }

        return var2;
    }
}

