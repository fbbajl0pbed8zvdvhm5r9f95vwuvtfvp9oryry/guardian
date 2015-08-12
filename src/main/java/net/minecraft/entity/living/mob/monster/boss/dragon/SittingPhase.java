package net.minecraft.entity.living.mob.monster.boss.dragon;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.projectile.AbstractArrowEntity;

public abstract class SittingPhase extends AbstractEnderDragonPhaseInstance {
    public SittingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public boolean isSitting() {
        return true;
    }

    @Override
    public float damage(EnderDragonPart enderDragonPart, DamageSource damageSource, float f) {
        if (damageSource.getSource() instanceof AbstractArrowEntity) {
            damageSource.getSource().setOnFireFor(1);
            return 0.0F;
        } else {
            return super.damage(enderDragonPart, damageSource, f);
        }
    }
}

