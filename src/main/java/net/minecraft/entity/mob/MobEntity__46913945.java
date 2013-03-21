package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__46913945 implements Callable {
    MobEntity__46913945(MobEntity var1, StatusEffectInstance var2) {
        this.f_26670247 = var1;
        this.f_35310191 = var2;
    }

    public String call() {
        return this.f_35310191.isAmbient() + "";
    }
}

