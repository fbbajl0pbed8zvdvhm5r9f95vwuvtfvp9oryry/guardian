package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__8432855 implements Callable {
    MobEntity__8432855(MobEntity var1, StatusEffectInstance var2) {
        this.f_6259632 = var1;
        this.f_0014359 = var2;
    }

    public String call() {
        return this.f_0014359.getId() + "";
    }
}

