package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__5892782 implements Callable {
    MobEntity__5892782(MobEntity var1, StatusEffectInstance var2) {
        this.f_2999367 = var1;
        this.f_6619124 = var2;
    }

    public String call() {
        return this.f_6619124.getAmplifier() + "";
    }
}

