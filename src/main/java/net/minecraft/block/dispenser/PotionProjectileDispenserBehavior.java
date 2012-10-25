package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

class PotionProjectileDispenserBehavior extends ProjectileDispenserBehavior {
    PotionProjectileDispenserBehavior(PotionDispenserBehavior var1, ItemStack var2) {
        this.potionDispenserBehavior = var1;
        this.stack = var2;
    }

    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        return new PotionEntity(var1, var2.getX(), var2.getY(), var2.getZ(), this.stack.copy());
    }

    @Override
    protected float getVariation() {
        return super.getVariation() * 0.5F;
    }

    @Override
    protected float getForce() {
        return super.getForce() * 1.25F;
    }
}

