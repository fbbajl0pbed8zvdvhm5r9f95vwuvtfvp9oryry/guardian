package net.minecraft;

import net.minecraft.block.dispenser.ProjectileDispenserBehavior;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

class class_4918 extends ProjectileDispenserBehavior {
    class_4918(class_4917 var1, ItemStack var2) {
        this.field_11741 = var1;
        this.field_11740 = var2;
    }

    @Override
    protected Projectile getProjectile(World var1, Position var2) {
        return new PotionEntity(var1, var2.getX(), var2.getY(), var2.getZ(), this.field_11740.copy());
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

