package net.minecraft;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

final class Bootstrap__91057592 extends DispenseProjectileBehavior {
    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
        return new SnowballEntity(var1, var2.getX(), var2.getY(), var2.getZ());
    }
}

