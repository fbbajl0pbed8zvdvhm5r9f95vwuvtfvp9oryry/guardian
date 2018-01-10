package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

public interface EnderDragon {
    World getWorld();

    boolean takeDamage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f);

    EntityType<?> getType();
}

