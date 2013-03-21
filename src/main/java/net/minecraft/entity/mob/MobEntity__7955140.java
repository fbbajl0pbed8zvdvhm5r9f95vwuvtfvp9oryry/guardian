package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__7955140 implements Callable {
    MobEntity__7955140(MobEntity var1, StatusEffectInstance var2) {
        this.f_3699965 = var1;
        this.f_8142505 = var2;
    }

    public String call() {
        return this.f_8142505.getDuration() + "";
    }
}

