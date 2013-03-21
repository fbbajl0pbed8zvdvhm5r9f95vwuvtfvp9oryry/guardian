package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__30664813 implements Callable {
    MobEntity__30664813(MobEntity var1, StatusEffectInstance var2) {
        this.f_61064392 = var1;
        this.f_08660104 = var2;
    }

    public String call() {
        return this.f_08660104.getDuration() + "";
    }
}

