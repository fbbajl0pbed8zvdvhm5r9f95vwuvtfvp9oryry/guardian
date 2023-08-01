package net.minecraft.world.effect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

class HungerMobEffect extends MobEffect {
    protected HungerMobEffect(MobEffectCategory mobEffectCategory, int i) {
        super(mobEffectCategory, i);
    }

    public void applyEffectTick(LivingEntity livingEntity, int i) {
        super.applyEffectTick(livingEntity, i);
        if (livingEntity instanceof Player player) {
            player.causeFoodExhaustion(0.005F * (float)(i + 1));
        }

    }

    public boolean shouldApplyEffectTickThisTick(int i, int j) {
        return true;
    }
}

