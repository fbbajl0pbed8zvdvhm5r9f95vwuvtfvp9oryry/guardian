package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class XPBottleDispenserBehavior extends ProjectileDispenserBehavior {
    public XPBottleDispenserBehavior(MinecraftServer var1) {
        this.field_5287 = var1;
    }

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

