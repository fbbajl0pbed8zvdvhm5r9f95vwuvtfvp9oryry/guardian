package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

public class MinecraftServer__6289161 extends DispenseProjectileBehavior {
    public MinecraftServer__6289161(MinecraftServer var1) {
        this.f_9630275 = var1;
    }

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

