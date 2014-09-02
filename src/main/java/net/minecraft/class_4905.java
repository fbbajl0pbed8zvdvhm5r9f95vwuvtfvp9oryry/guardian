package net.minecraft;

import net.minecraft.block.dispenser.ProjectileDispenserBehavior;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

final class class_4905 extends ProjectileDispenserBehavior {
    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        AbstractArrowEntity var3 = new AbstractArrowEntity(var1, var2.getX(), var2.getY(), var2.getZ());
        var3.pickup = 1;
        return var3;
    }
}

