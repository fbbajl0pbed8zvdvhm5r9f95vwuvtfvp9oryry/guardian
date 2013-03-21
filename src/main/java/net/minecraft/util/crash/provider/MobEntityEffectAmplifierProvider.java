package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;

class MobEntityEffectAmplifierProvider implements Callable {
    MobEntityEffectAmplifierProvider(MobEntity var1, StatusEffectInstance var2) {
        this.mobEntity = var1;
        this.statusEffectInstance = var2;
    }

    public String call() {
        return this.statusEffectInstance.getAmplifier() + "";
    }
}

