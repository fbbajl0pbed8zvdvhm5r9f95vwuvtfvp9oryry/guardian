package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public abstract class DispenseProjectileBehavior extends DispenseItemBehavior {
    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        IPosition var4 = DispenserBlock.getDispensePos(var1);
        Direction var5 = DispenserBlock.getDirection(var1.getBlockMetadata());
        Dispensable var6 = this.createProjectile(var3, var4);
        var6.dispense(var5.getOffsetX(), var5.getOffsetY() + 0.1F, var5.getOffsetZ(), this.getForce(), this.getVariation());
        var3.addEntity((Entity)var6);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        var1.getWorld().doEvent(1002, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }

    protected abstract Dispensable createProjectile(World world, IPosition iPosition);

    protected float getVariation() {
        return 6.0F;
    }

    protected float getForce() {
        return 1.1F;
    }
}

