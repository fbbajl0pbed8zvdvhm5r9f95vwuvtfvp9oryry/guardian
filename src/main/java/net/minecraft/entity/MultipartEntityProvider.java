package net.minecraft.entity;

import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

public interface MultipartEntityProvider {
    World getServerWorld();

    boolean method_2896(EnderDragonPart enderDragonPart, DamageSource damageSource, int i);
}

