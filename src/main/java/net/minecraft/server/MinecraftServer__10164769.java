package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

public class MinecraftServer__10164769 extends DispenseProjectileBehavior {
    public MinecraftServer__10164769(MinecraftServer var1) {
        this.f_97930558 = var1;
    }

    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
        ArrowEntity var3 = new ArrowEntity(var1, var2.getX(), var2.getY(), var2.getZ());
        var3.pickup = 1;
        return var3;
    }
}

