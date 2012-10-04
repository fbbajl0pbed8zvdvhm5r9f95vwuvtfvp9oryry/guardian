package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

public class MinecraftServer__4440484 extends DispenseProjectileBehavior {
    public MinecraftServer__4440484(MinecraftServer var1) {
        this.f_5919855 = var1;
    }

    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
        return new EggEntity(var1, var2.getX(), var2.getY(), var2.getZ());
    }
}

