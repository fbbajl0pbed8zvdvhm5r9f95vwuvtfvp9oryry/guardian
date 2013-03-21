package net.minecraft.entity.mob;

import java.util.concurrent.Callable;
import net.minecraft.entity.mob.effect.StatusEffectInstance;

class MobEntity__5584504 implements Callable {
    MobEntity__5584504(MobEntity var1, StatusEffectInstance var2) {
        this.f_6462105 = var1;
        this.f_9366970 = var2;
    }

    public String call() {
        return this.f_9366970.isSplash() + "";
    }
}

