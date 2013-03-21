package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;

class MobEntityEffectIDProvider implements Callable {
    MobEntityEffectIDProvider(MobEntity var1, StatusEffectInstance var2) {
        this.field_6129 = var1;
        this.field_6128 = var2;
    }

    public String call() {
        return this.field_6128.getEffectId() + "";
    }
}

