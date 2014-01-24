package net.minecraft;

import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;

final class Bootstrap__61132505 extends DispenseItemBehavior {
    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockMetadata());
        double var4 = var1.getX() + var3.getOffsetX();
        double var6 = var1.getPos().getY() + 0.2F;
        double var8 = var1.getZ() + var3.getOffsetZ();
        Entity var10 = SpawnEggItem.spawnEntity(var1.getWorld(), var2.getMetadata(), var4, var6, var8);
        if (var10 instanceof LivingEntity && var2.hasCustomHoverName()) {
            ((MobEntity)var10).setCustomName(var2.getHoverName());
        }

        var2.split(1);
        return var2;
    }
}

