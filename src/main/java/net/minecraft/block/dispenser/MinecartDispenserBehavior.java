package net.minecraft.block.dispenser;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MinecartItem;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class MinecartDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        World var4 = var1.getWorld();
        double var5 = var1.getX() + var3.getOffsetX() * 1.125F;
        double var7 = var1.getY() + var3.getOffsetY() * 1.125F;
        double var9 = var1.getZ() + var3.getOffsetZ() * 1.125F;
        int var11 = var1.getBlockX() + var3.getOffsetX();
        int var12 = var1.getBlockY() + var3.getOffsetY();
        int var13 = var1.getBlockZ() + var3.getOffsetZ();
        Block var14 = var4.getBlock(var11, var12, var13);
        double var15;
        if (AbstractRailBlock.isRail(var14)) {
            var15 = 0.0;
        } else {
            if (var14.getMaterial() != Material.AIR || !AbstractRailBlock.isRail(var4.getBlock(var11, var12 - 1, var13))) {
                return this.itemDispenserBehavior.dispense(var1, var2);
            }

            var15 = -1.0;
        }

        AbstractMinecartEntity var17 = AbstractMinecartEntity.method_5410(var4, var5, var7 + var15, var9, ((MinecartItem)var2.getItem()).field_4381);
        if (var2.hasCustomName()) {
            var17.method_5411(var2.getCustomName());
        }

        var4.spawnEntity(var17);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1000, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }
}

