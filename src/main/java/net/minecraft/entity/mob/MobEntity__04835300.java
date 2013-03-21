package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__04835300 implements Callable {
    MobEntity__04835300(MobEntity var1, StatusEffectInstance var2) {
        this.f_28106781 = var1;
        this.f_23277809 = var2;
    }

    public String call() {
        return this.f_23277809.getId() + "";
    }
}

