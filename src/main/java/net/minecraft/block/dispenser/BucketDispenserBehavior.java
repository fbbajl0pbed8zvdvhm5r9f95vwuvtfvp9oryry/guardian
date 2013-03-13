package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class BucketDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY() + var3.getOffsetY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        Material var8 = var4.getMaterial(var5, var6, var7);
        int var9 = var4.getBlockData(var5, var6, var7);
        Item var10;
        if (Material.WATER.equals(var8) && var9 == 0) {
            var10 = Item.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var8) || var9 != 0) {
                return super.dispenseSilently(var1, var2);
            }

            var10 = Item.LAVA_BUCKET;
        }

        var4.method_4722(var5, var6, var7);
        if (--var2.count == 0) {
            var2.id = var10.id;
            var2.count = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).addToFirstFreeSlot(new ItemStack(var10)) < 0) {
            this.itemDispenserBehavior.dispense(var1, new ItemStack(var10));
        }

        return var2;
    }
}

