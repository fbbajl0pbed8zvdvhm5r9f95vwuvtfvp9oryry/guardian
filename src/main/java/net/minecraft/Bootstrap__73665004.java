package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__73665004 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        Material var8 = var4.getBlock(var5, var6, var7).getMaterial();
        int var9 = var4.getBlockMetadata(var5, var6, var7);
        Item var10;
        if (Material.WATER.equals(var8) && var9 == 0) {
            var10 = Items.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var8) || var9 != 0) {
                return super.dispenseItem(var1, var2);
            }

            var10 = Items.LAVA_BUCKET;
        }

        var4.removeBlock(var5, var6, var7);
        if (--var2.size == 0) {
            var2.setItem(var10);
            var2.size = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).insertItem(new ItemStack(var10)) < 0) {
            this.fallback.dispense(var1, new ItemStack(var10));
        }

        return var2;
    }
}

