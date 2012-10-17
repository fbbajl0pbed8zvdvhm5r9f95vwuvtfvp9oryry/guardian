package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;

public class MinecraftServer__49887269 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback;

    public MinecraftServer__49887269(MinecraftServer var1) {
        this.f_84139661 = var1;
        this.fallback = new DispenseItemBehavior();
    }

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        BucketItem var3 = (BucketItem)var2.getItem();
        int var4 = var1.getBlockX();
        int var5 = var1.getBlockY();
        int var6 = var1.getBlockZ();
        Direction var7 = Direction.byId(var1.getBlockMetadata());
        if (var3.place(var1.getWorld(), var4, var5, var6, var4 + var7.getOffsetX(), var5, var6 + var7.getOffsetZ())) {
            var2.id = Item.BUCKET.id;
            var2.size = 1;
            return var2;
        } else {
            return this.fallback.dispense(var1, var2);
        }
    }
}

