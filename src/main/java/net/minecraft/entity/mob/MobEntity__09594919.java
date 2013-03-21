package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__09594919 implements Callable {
    MobEntity__09594919(MobEntity var1, StatusEffectInstance var2) {
        this.f_39343137 = var1;
        this.f_22186460 = var2;
    }

    public String call() {
        return this.f_22186460.getAmplifier() + "";
    }
}

