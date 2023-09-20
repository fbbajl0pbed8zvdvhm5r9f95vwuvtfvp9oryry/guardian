package net.minecraft.world.effect;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

class HealOrHarmMobEffect extends InstantenousMobEffect {
    private final boolean isHarm;

    public HealOrHarmMobEffect(MobEffectCategory category, int color, boolean isHarm) {
        super(category, color);
        this.isHarm = isHarm;
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        super.applyEffectTick(livingEntity, amplifier);
        if (this.isHarm == livingEntity.isInvertedHealAndHarm()) {
            livingEntity.heal(Math.max(4 << amplifier, 0));
        } else {
            livingEntity.hurt(livingEntity.damageSources().magic(), 6 << amplifier);
        }
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, LivingEntity livingEntity, int amplifier, double health) {
        if (this.isHarm == livingEntity.isInvertedHealAndHarm()) {
            int i = (int)(health * (4 << amplifier) + 0.5);
            livingEntity.heal(i);
        } else {
            int j = (int)(health * (6 << amplifier) + 0.5);
            if (source == null) {
                livingEntity.hurt(livingEntity.damageSources().magic(), j);
            } else {
                livingEntity.hurt(livingEntity.damageSources().indirectMagic(source, indirectSource), j);
            }
        }
    }
}

