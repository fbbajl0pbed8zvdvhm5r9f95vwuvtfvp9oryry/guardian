package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__73665004 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        Material var5 = var3.getBlockState(var4).getBlock().getMaterial();
        int var6 = var3.getBlockMetadata(var4);
        Item var7;
        if (Material.WATER.equals(var5) && var6 == 0) {
            var7 = Items.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var5) || var6 != 0) {
                return super.dispenseItem(var1, var2);
            }

            var7 = Items.LAVA_BUCKET;
        }

        var3.removeBlock(var4);
        if (--var2.size == 0) {
            var2.setItem(var7);
            var2.size = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).insertItem(new ItemStack(var7)) < 0) {
            this.fallback.dispense(var1, new ItemStack(var7));
        }

        return var2;
    }
}

