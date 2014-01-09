package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;

final class Bootstrap__49887269 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        BucketItem var3 = (BucketItem)var2.getItem();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        if (var3.place(var1.getWorld(), var4)) {
            var2.setItem(Items.BUCKET);
            var2.size = 1;
            return var2;
        } else {
            return this.fallback.dispense(var1, var2);
        }
    }
}

