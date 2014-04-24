package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;

class EndermanEntity__47257802 implements Predicate {
    EndermanEntity__47257802(EndermanEntity var1) {
        this.f_90724945 = var1;
    }

    public boolean apply(EndermiteEntity var1) {
        return var1.isPlayerSpawned();
    }
}

