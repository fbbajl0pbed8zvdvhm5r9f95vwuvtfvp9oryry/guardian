package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.World;

class MinecraftServer__45686073__24985645 extends DispenseProjectileBehavior {
    MinecraftServer__45686073__24985645(MinecraftServer__45686073 var1, ItemStack var2) {
        this.f_95878036 = var1;
        this.f_48558187 = var2;
    }

    @Override
    protected Dispensable createProjectile(World var1, IPosition var2) {
        return new PotionEntity(var1, var2.getX(), var2.getY(), var2.getZ(), this.f_48558187.getMetadata());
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

