package net.minecraft;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

final class Bootstrap__29490797 extends DispenseProjectileBehavior {
    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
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

