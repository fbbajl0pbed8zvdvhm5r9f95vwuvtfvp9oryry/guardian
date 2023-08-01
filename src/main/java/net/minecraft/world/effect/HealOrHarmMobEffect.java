package net.minecraft.world.effect;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

class HealOrHarmMobEffect extends InstantenousMobEffect {
    private final boolean isHarm;

    public HealOrHarmMobEffect(MobEffectCategory mobEffectCategory, int i, boolean bl) {
        super(mobEffectCategory, i);
        this.isHarm = bl;
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int i) {
        super.applyEffectTick(livingEntity, i);
        if (this.isHarm == livingEntity.isInvertedHealAndHarm()) {
            livingEntity.heal(Math.max(4 << i, 0));
        } else {
            livingEntity.hurt(livingEntity.damageSources().magic(), 6 << i);
        }
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity entity, @Nullable Entity entity2, LivingEntity livingEntity, int i, double d) {
        if (this.isHarm == livingEntity.isInvertedHealAndHarm()) {
            int j = (int)(d * (4 << i) + 0.5);
            livingEntity.heal(j);
        } else {
            int k = (int)(d * (6 << i) + 0.5);
            if (entity == null) {
                livingEntity.hurt(livingEntity.damageSources().magic(), k);
            } else {
                livingEntity.hurt(livingEntity.damageSources().indirectMagic(entity, entity2), k);
            }
        }
    }
}

