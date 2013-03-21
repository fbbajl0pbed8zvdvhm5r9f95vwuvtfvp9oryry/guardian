package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__2385994 implements Callable {
    MobEntity__2385994(MobEntity var1, StatusEffectInstance var2) {
        this.f_3662780 = var1;
        this.f_2778602 = var2;
    }

    public String call() {
        return this.f_2778602.isAmbient() + "";
    }
}

