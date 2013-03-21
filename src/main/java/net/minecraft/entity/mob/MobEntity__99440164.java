package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__99440164 implements Callable {
    MobEntity__99440164(MobEntity var1, StatusEffectInstance var2) {
        this.f_73652818 = var1;
        this.f_03151068 = var2;
    }

    public String call() {
        return StatusEffect.BY_ID[this.f_03151068.getId()].getTranslationKey();
    }
}

