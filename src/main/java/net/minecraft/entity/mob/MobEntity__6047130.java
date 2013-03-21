package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__6047130 implements Callable {
    MobEntity__6047130(MobEntity var1, StatusEffectInstance var2) {
        this.f_3359663 = var1;
        this.f_6149611 = var2;
    }

    public String call() {
        return StatusEffect.BY_ID[this.f_6149611.getId()].getTranslationKey();
    }
}

