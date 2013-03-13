package net.minecraft.block.dispenser;

import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public abstract class ProjectileDispenserBehavior extends ItemDispenserBehavior {
    @Override
    public ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        Position var4 = DispenserBlock.getPosition(var1);
        Direction var5 = DispenserBlock.getDirection(var1.getBlockStateData());
        Projectile var6 = this.getProjectile(var3, var4);
        var6.setVelocity(var5.getOffsetX(), var5.getOffsetY() + 0.1F, var5.getOffsetZ(), this.getForce(), this.getVariation());
        var3.spawnEntity((Entity)var6);
        var2.split(1);
        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        var1.getWorld().dispatchEvent(1002, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), 0);
    }

    protected abstract Projectile getProjectile(World world, Position pos);

    protected float getVariation() {
        return 6.0F;
    }

    protected float getForce() {
        return 1.1F;
    }
}

