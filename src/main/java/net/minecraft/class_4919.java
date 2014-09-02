package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;

final class class_4919 extends ItemDispenserBehavior {
    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        double var4 = var1.getX() + var3.getOffsetX();
        double var6 = var1.getBlockPos().getY() + 0.2F;
        double var8 = var1.getZ() + var3.getOffsetZ();
        Entity var10 = SpawnEggItem.spawnEntity(var1.getWorld(), var2.getData(), var4, var6, var8);
        if (var10 instanceof LivingEntity && var2.hasCustomName()) {
            ((MobEntity)var10).setCustomName(var2.getCustomName());
        }

        var2.split(1);
        return var2;
    }
}

