package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

public interface RangedAttackMob {
    void doRangedAttack(LivingEntity livingEntity, float f);

    @Environment(EnvType.CLIENT)
    boolean isAggressive();

    void setAggressive(boolean bl);
}

