package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

final class XPBottleDispenserBehavior extends ProjectileDispenserBehavior {
    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        return new ExperienceBottleEntity(var1, var2.getX(), var2.getY(), var2.getZ());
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

