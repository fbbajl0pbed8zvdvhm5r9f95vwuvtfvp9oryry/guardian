package net.minecraft.block.dispenser;

import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class ArrowDispenserBehavior extends ProjectileDispenserBehavior {
    public ArrowDispenserBehavior(MinecraftServer var1) {
        this.field_5278 = var1;
    }

    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        AbstractArrowEntity var3 = new AbstractArrowEntity(var1, var2.getX(), var2.getY(), var2.getZ());
        var3.pickup = 1;
        return var3;
    }
}

