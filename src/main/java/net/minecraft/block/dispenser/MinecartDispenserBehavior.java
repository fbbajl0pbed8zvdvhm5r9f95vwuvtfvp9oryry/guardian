package net.minecraft.block.dispenser;

import net.minecraft.block.RailBlock;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MinecartItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MinecartDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior;

    public MinecartDispenserBehavior(MinecraftServer var1) {
        this.field_5295 = var1;
        this.itemDispenserBehavior = new ItemDispenserBehavior();
    }

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = Direction.getById(var1.getBlockStateData());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY();
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        int var11 = var1.getBlockX() + var3.getOffsetX();
        int var12 = var1.getBlockY();
        int var13 = var1.getBlockZ() + var3.getOffsetZ();
        int var14 = var4.getBlock(var11, var12, var13);
        double var15;
        if (RailBlock.method_354(var14)) {
            var15 = 0.0;
        } else {
            if (var14 != 0 || !RailBlock.method_354(var4.getBlock(var11, var12 - 1, var13))) {
                return this.itemDispenserBehavior.dispense(var1, var2);
            }

            var15 = -1.0;
        }

        AbstractMinecartEntity var17 = new AbstractMinecartEntity(var4, var5, var7 + var15, var9, ((MinecartItem)var2.getItem()).field_4381);
        var4.spawnEntity(var17);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

