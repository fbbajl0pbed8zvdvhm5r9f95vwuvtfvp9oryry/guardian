package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

final class SnowballDispenserBehavior extends ProjectileDispenserBehavior {
    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        return new SnowballEntity(var1, var2.getX(), var2.getY(), var2.getZ());
    }
}

