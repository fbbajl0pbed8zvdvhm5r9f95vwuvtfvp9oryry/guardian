package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;

final class class_4906 extends ItemDispenserBehavior {
    private final ItemDispenserBehavior field_11743 = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        BucketItem var3 = (BucketItem)var2.getItem();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        if (var3.empty(var1.getWorld(), var4)) {
            var2.setItem(Items.BUCKET);
            var2.count = 1;
            return var2;
        } else {
            return this.field_11743.dispense(var1, var2);
        }
    }
}

