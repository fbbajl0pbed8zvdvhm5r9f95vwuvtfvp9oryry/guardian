package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

public class MinecraftServer__91057592 extends DispenseProjectileBehavior {
    public MinecraftServer__91057592(MinecraftServer var1) {
        this.f_88152912 = var1;
    }

    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
        return new SnowballEntity(var1, var2.getX(), var2.getY(), var2.getZ());
    }
}

