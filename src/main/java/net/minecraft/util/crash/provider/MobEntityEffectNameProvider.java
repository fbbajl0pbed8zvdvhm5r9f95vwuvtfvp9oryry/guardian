package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;

class MobEntityEffectNameProvider implements Callable {
    MobEntityEffectNameProvider(MobEntity var1, StatusEffectInstance var2) {
        this.field_6127 = var1;
        this.field_6126 = var2;
    }

    public String call() {
        return StatusEffect.STATUS_EFFECTS[this.field_6126.getEffectId()].getTranslationKey();
    }
}

