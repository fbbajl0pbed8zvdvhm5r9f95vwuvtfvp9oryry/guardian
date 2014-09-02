package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;

class class_4542 implements Predicate {
    class_4542(EndermanEntity var1) {
        this.field_12055 = var1;
    }

    public boolean apply(EndermiteEntity var1) {
        return var1.isPlayerSpawned();
    }
}

