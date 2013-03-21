package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__69052453 implements Callable {
    MobEntity__69052453(MobEntity var1, StatusEffectInstance var2) {
        this.f_13699968 = var1;
        this.f_00425051 = var2;
    }

    public String call() {
        return this.f_00425051.isSplash() + "";
    }
}

