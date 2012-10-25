package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class EggDispenserBehavior extends ProjectileDispenserBehavior {
    public EggDispenserBehavior(MinecraftServer var1) {
        this.field_5285 = var1;
    }

    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        return new EggEntity(var1, var2.getX(), var2.getY(), var2.getZ());
    }
}

