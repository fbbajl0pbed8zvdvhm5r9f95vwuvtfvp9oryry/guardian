package net.minecraft.block.dispenser;

import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;

public class FluidDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior;

    public FluidDispenserBehavior(MinecraftServer var1) {
        this.field_5281 = var1;
        this.itemDispenserBehavior = new ItemDispenserBehavior();
    }

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        BucketItem var3 = (BucketItem)var2.getItem();
        int var4 = var1.getBlockX();
        int var5 = var1.getBlockY();
        int var6 = var1.getBlockZ();
        Direction var7 = Direction.getById(var1.getBlockStateData());
        if (var3.method_3312(var1.getWorld(), var4, var5, var6, var4 + var7.getOffsetX(), var5, var6 + var7.getOffsetZ())) {
            var2.id = Item.BUCKET.id;
            var2.count = 1;
            return var2;
        } else {
            return this.itemDispenserBehavior.dispense(var1, var2);
        }
    }
}

